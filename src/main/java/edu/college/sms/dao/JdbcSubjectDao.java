package edu.college.sms.dao;

import edu.college.sms.database.DatabaseConfig;
import edu.college.sms.exception.DataAccessException;
import edu.college.sms.exception.ValidationException;
import edu.college.sms.model.Subject;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public final class JdbcSubjectDao implements SubjectDao {
    private final DatabaseConfig database;

    public JdbcSubjectDao(DatabaseConfig database) {
        this.database = database;
    }

    @Override
    public Subject save(Subject subject) {
        String sql = """
                INSERT INTO subjects (subject_code, subject_name, department, semester)
                VALUES (?, ?, ?, ?)
                """;
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, subject.subjectCode());
            statement.setString(2, subject.subjectName());
            statement.setString(3, subject.department());
            statement.setInt(4, subject.semester());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("The database did not return the new subject ID.");
                }
                return new Subject(keys.getLong(1), subject.subjectCode(), subject.subjectName(),
                        subject.department(), subject.semester());
            }
        } catch (SQLException exception) {
            if (exception.getSQLState() != null && exception.getSQLState().startsWith("23")) {
                throw new ValidationException("That subject code already exists.");
            }
            throw new DataAccessException("Could not save subject.", exception);
        }
    }

    @Override
    public List<Subject> findAll() {
        List<Subject> subjects = new ArrayList<>();
        String sql = "SELECT id, subject_code, subject_name, department, semester "
                + "FROM subjects ORDER BY department, semester, subject_code";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                subjects.add(new Subject(result.getLong("id"), result.getString("subject_code"),
                        result.getString("subject_name"), result.getString("department"),
                        result.getInt("semester")));
            }
            return subjects;
        } catch (SQLException exception) {
            throw new DataAccessException("Could not load subjects.", exception);
        }
    }
}
