package edu.college.sms;

import edu.college.sms.dao.JdbcStudentDao;
import edu.college.sms.database.DatabaseConfig;
import edu.college.sms.exception.DataAccessException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class DatabaseFailureTest {
    @Test
    void reportsConnectionFailuresAsDataAccessErrors() {
        DatabaseConfig unavailable = new DatabaseConfig(
                "jdbc:h2:tcp://127.0.0.1:1/unavailable", "sa", "");

        assertThrows(DataAccessException.class, () -> new JdbcStudentDao(unavailable).findAll());
    }
}
