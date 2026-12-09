package edu.college.sms;

import edu.college.sms.dao.JdbcMarkDao;
import edu.college.sms.dao.JdbcStudentDao;
import edu.college.sms.dao.JdbcSubjectDao;
import edu.college.sms.database.DatabaseConfig;
import edu.college.sms.service.AcademicService;
import edu.college.sms.service.DashboardService;
import edu.college.sms.service.StudentService;
import edu.college.sms.ui.MainFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.sql.Connection;
import java.sql.SQLException;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                DatabaseConfig database = DatabaseConfig.fromEnvironment();
                try (Connection ignored = database.getConnection()) {
                    // Fail before opening the UI when the configured database is unavailable.
                }
                JdbcStudentDao studentDao = new JdbcStudentDao(database);
                JdbcSubjectDao subjectDao = new JdbcSubjectDao(database);
                JdbcMarkDao markDao = new JdbcMarkDao(database);

                StudentService studentService = new StudentService(studentDao, markDao);
                AcademicService academicService = new AcademicService(markDao, subjectDao, studentDao);
                DashboardService dashboardService = new DashboardService(studentDao, markDao);

                new MainFrame(studentService, academicService, dashboardService).setVisible(true);
            } catch (SQLException | RuntimeException exception) {
                JOptionPane.showMessageDialog(
                        null,
                        "Could not connect to the database.\n\n"
                                + exception.getMessage()
                                + "\n\nCheck that MySQL is running and the database credentials are configured.",
                        "Database connection failed",
                        JOptionPane.ERROR_MESSAGE
                );
            } catch (Exception exception) {
                JOptionPane.showMessageDialog(
                        null, "Could not start the application: " + exception.getMessage(),
                        "Startup error", JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}
