package edu.college.sms.dao;

import edu.college.sms.database.DatabaseConfig;
import edu.college.sms.exception.DataAccessException;
import edu.college.sms.exception.ValidationException;
import edu.college.sms.model.AcademicRecord;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class JdbcMarkDao implements MarkDao {
    private static final String GRADE_POINTS =
            "CASE WHEN m.marks >= 90 THEN 10 WHEN m.marks >= 80 THEN 9 "
                    + "WHEN m.marks >= 70 THEN 8 WHEN m.marks >= 60 THEN 7 "
                    + "WHEN m.marks >= 50 THEN 6 WHEN m.marks >= 40 THEN 5 ELSE 0 END";
    private final DatabaseConfig database;

    public JdbcMarkDao(DatabaseConfig database) {
        this.database = database;
    }

    @Override
    public long save(long studentId, long subjectId, BigDecimal marks) {
        String sql = "INSERT INTO marks (student_id, subject_id, marks) VALUES (?, ?, ?)";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, studentId);
            statement.setLong(2, subjectId);
            statement.setBigDecimal(3, marks);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("The database did not return the new mark ID.");
                }
                return keys.getLong(1);
            }
        } catch (SQLException exception) {
            if (exception.getSQLState() != null && exception.getSQLState().startsWith("23")) {
                throw new ValidationException("A mark already exists for this student and subject, "
                        + "or the selected student/subject no longer exists.");
            }
            throw new DataAccessException("Could not save marks.", exception);
        }
    }

    @Override
    public void update(long markId, BigDecimal marks) {
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement("UPDATE marks SET marks = ? WHERE id = ?")) {
            statement.setBigDecimal(1, marks);
            statement.setLong(2, markId);
            if (statement.executeUpdate() == 0) {
                throw new ValidationException("The selected academic record no longer exists.");
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Could not update marks.", exception);
        }
    }

    @Override
    public void delete(long markId) {
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM marks WHERE id = ?")) {
            statement.setLong(1, markId);
            if (statement.executeUpdate() == 0) {
                throw new ValidationException("The selected academic record no longer exists.");
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Could not delete academic record.", exception);
        }
    }

    @Override
    public List<AcademicRecord> findAll() {
        String sql = """
                SELECT m.id AS mark_id, s.id AS student_id, s.usn, s.full_name,
                       u.id AS subject_id, u.subject_code, u.subject_name, m.marks,
                       totals.percentage, totals.cgpa
                FROM marks m
                JOIN students s ON s.id = m.student_id
                JOIN subjects u ON u.id = m.subject_id
                JOIN (
                    SELECT student_id, ROUND(AVG(marks), 2) AS percentage,
                           ROUND(AVG(%s), 2) AS cgpa
                    FROM marks m GROUP BY student_id
                ) totals ON totals.student_id = s.id
                ORDER BY s.full_name, u.subject_code
                """.formatted(GRADE_POINTS);
        List<AcademicRecord> records = new ArrayList<>();
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                records.add(new AcademicRecord(result.getLong("mark_id"), result.getLong("student_id"),
                        result.getString("usn"), result.getString("full_name"),
                        result.getLong("subject_id"), result.getString("subject_code"),
                        result.getString("subject_name"), result.getBigDecimal("marks"),
                        scaleTwo(result.getBigDecimal("percentage")), scaleTwo(result.getBigDecimal("cgpa"))));
            }
            return records;
        } catch (SQLException exception) {
            throw new DataAccessException("Could not load academic records.", exception);
        }
    }

    @Override
    public Map<Long, BigDecimal> findCgpaByStudent() {
        String sql = "SELECT student_id, ROUND(AVG(" + GRADE_POINTS + "), 2) AS cgpa "
                + "FROM marks m GROUP BY student_id";
        Map<Long, BigDecimal> results = new LinkedHashMap<>();
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                results.put(result.getLong("student_id"), scaleTwo(result.getBigDecimal("cgpa")));
            }
            return results;
        } catch (SQLException exception) {
            throw new DataAccessException("Could not calculate student CGPAs.", exception);
        }
    }

    private static BigDecimal scaleTwo(BigDecimal value) {
        return value == null ? BigDecimal.ZERO.setScale(2) : value.setScale(2, java.math.RoundingMode.HALF_UP);
    }
}
