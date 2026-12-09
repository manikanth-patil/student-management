package edu.college.sms.dao;

import edu.college.sms.database.DatabaseConfig;
import edu.college.sms.exception.DataAccessException;
import edu.college.sms.exception.DuplicateUsnException;
import edu.college.sms.exception.ValidationException;
import edu.college.sms.model.Student;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class JdbcStudentDao implements StudentDao {
    private static final String COLUMNS =
            "id, usn, full_name, email, department, semester, birth_date, phone";
    private final DatabaseConfig database;

    public JdbcStudentDao(DatabaseConfig database) {
        this.database = database;
    }

    @Override
    public Student save(Student student) {
        String sql = """
                INSERT INTO students (usn, full_name, email, department, semester, birth_date, phone)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindStudent(statement, student);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("The database did not return the new student ID.");
                }
                return withId(student, keys.getLong(1));
            }
        } catch (SQLException exception) {
            if (isConstraintViolation(exception)) {
                throw new DuplicateUsnException(student.usn());
            }
            throw new DataAccessException("Could not save student.", exception);
        }
    }

    @Override
    public void update(Student student) {
        String sql = """
                UPDATE students
                SET usn = ?, full_name = ?, email = ?, department = ?, semester = ?, birth_date = ?, phone = ?
                WHERE id = ?
                """;
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindStudent(statement, student);
            statement.setLong(8, student.id());
            int changed = statement.executeUpdate();
            if (changed == 0) {
                throw new ValidationException("The selected student no longer exists.");
            }
        } catch (SQLException exception) {
            if (isConstraintViolation(exception)) {
                throw new DuplicateUsnException(student.usn());
            }
            throw new DataAccessException("Could not update student.", exception);
        }
    }

    @Override
    public void delete(long id) {
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM students WHERE id = ?")) {
            statement.setLong(1, id);
            if (statement.executeUpdate() == 0) {
                throw new ValidationException("The selected student no longer exists.");
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Could not delete student.", exception);
        }
    }

    @Override
    public Optional<Student> findByUsn(String usn) {
        String sql = "SELECT " + COLUMNS + " FROM students WHERE usn = ?";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, usn);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(readStudent(result)) : Optional.empty();
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Could not find student by USN.", exception);
        }
    }

    @Override
    public List<Student> findAll() {
        return query("SELECT " + COLUMNS + " FROM students ORDER BY full_name, usn");
    }

    @Override
    public List<Student> search(String query, String department) {
        StringBuilder sql = new StringBuilder("SELECT ").append(COLUMNS)
                .append(" FROM students WHERE (? = '' OR LOWER(usn) LIKE ? OR LOWER(full_name) LIKE ?)")
                .append(" AND (? = '' OR department = ?) ORDER BY full_name, usn");
        String normalized = query == null ? "" : query.trim().toLowerCase();
        String selectedDepartment = department == null ? "" : department.trim();
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            statement.setString(1, normalized);
            statement.setString(2, "%" + normalized + "%");
            statement.setString(3, "%" + normalized + "%");
            statement.setString(4, selectedDepartment);
            statement.setString(5, selectedDepartment);
            return readStudents(statement);
        } catch (SQLException exception) {
            throw new DataAccessException("Could not search students.", exception);
        }
    }

    @Override
    public long count() {
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM students");
             ResultSet result = statement.executeQuery()) {
            result.next();
            return result.getLong(1);
        } catch (SQLException exception) {
            throw new DataAccessException("Could not count students.", exception);
        }
    }

    @Override
    public Map<String, Long> countByDepartment() {
        String sql = "SELECT department, COUNT(*) AS student_count FROM students GROUP BY department ORDER BY department";
        Map<String, Long> counts = new LinkedHashMap<>();
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                counts.put(result.getString("department"), result.getLong("student_count"));
            }
            return counts;
        } catch (SQLException exception) {
            throw new DataAccessException("Could not count students by department.", exception);
        }
    }

    private List<Student> query(String sql) {
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            return readStudents(statement);
        } catch (SQLException exception) {
            throw new DataAccessException("Could not load students.", exception);
        }
    }

    private List<Student> readStudents(PreparedStatement statement) throws SQLException {
        List<Student> students = new ArrayList<>();
        try (ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                students.add(readStudent(result));
            }
        }
        return students;
    }

    private static Student readStudent(ResultSet result) throws SQLException {
        Date birthDate = result.getDate("birth_date");
        return new Student(
                result.getLong("id"),
                result.getString("usn"),
                result.getString("full_name"),
                result.getString("email"),
                result.getString("department"),
                result.getInt("semester"),
                birthDate == null ? null : birthDate.toLocalDate(),
                result.getString("phone")
        );
    }

    private static void bindStudent(PreparedStatement statement, Student student) throws SQLException {
        statement.setString(1, student.usn());
        statement.setString(2, student.fullName());
        statement.setString(3, student.email());
        statement.setString(4, student.department());
        statement.setInt(5, student.semester());
        if (student.birthDate() == null) {
            statement.setDate(6, null);
        } else {
            statement.setDate(6, Date.valueOf(student.birthDate()));
        }
        statement.setString(7, student.phone());
    }

    private static Student withId(Student student, long id) {
        return new Student(id, student.usn(), student.fullName(), student.email(),
                student.department(), student.semester(), student.birthDate(), student.phone());
    }

    private static boolean isConstraintViolation(SQLException exception) {
        return exception.getSQLState() != null && exception.getSQLState().startsWith("23");
    }
}
