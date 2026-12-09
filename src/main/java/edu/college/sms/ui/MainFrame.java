package edu.college.sms.ui;

import edu.college.sms.service.AcademicService;
import edu.college.sms.service.DashboardService;
import edu.college.sms.service.StudentService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

public final class MainFrame extends JFrame {
    private static final String DASHBOARD = "dashboard";
    private static final String STUDENTS = "students";
    private static final String ACADEMICS = "academics";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel content = new JPanel(cardLayout);
    private final DashboardPanel dashboardPanel;
    private final StudentsPanel studentsPanel;
    private final AcademicsPanel academicsPanel;

    public MainFrame(StudentService studentService, AcademicService academicService,
                     DashboardService dashboardService) {
        super("CampusDesk | Student Management");
        UiStyles.configureDefaults();
        dashboardPanel = new DashboardPanel(dashboardService);
        studentsPanel = new StudentsPanel(studentService, this::refreshDashboard);
        academicsPanel = new AcademicsPanel(academicService, this::refreshDashboard);

        content.add(dashboardPanel, DASHBOARD);
        content.add(studentsPanel, STUDENTS);
        content.add(academicsPanel, ACADEMICS);
        setLayout(new BorderLayout());
        add(buildSidebar(), BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
        setMinimumSize(new Dimension(1000, 680));
        setSize(1220, 790);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        showPage(DASHBOARD);
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(UiStyles.NAVY);
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));

        JPanel brand = new JPanel(new GridLayout(2, 1, 0, 4));
        brand.setOpaque(false);
        JLabel title = new JLabel("CampusDesk");
        title.setForeground(java.awt.Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        JLabel subtitle = new JLabel("STUDENT INFORMATION SYSTEM");
        subtitle.setForeground(new java.awt.Color(176, 190, 211));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        brand.add(title);
        brand.add(subtitle);
        sidebar.add(brand, BorderLayout.NORTH);

        JPanel navigation = new JPanel(new GridLayout(0, 1, 0, 8));
        navigation.setOpaque(false);
        navigation.setBorder(BorderFactory.createEmptyBorder(40, 0, 0, 0));
        navigation.add(navButton("Dashboard", DASHBOARD));
        navigation.add(navButton("Students", STUDENTS));
        navigation.add(navButton("Academics", ACADEMICS));
        sidebar.add(navigation, BorderLayout.CENTER);

        JLabel footer = new JLabel("College records • MySQL", SwingConstants.CENTER);
        footer.setForeground(new java.awt.Color(176, 190, 211));
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        sidebar.add(footer, BorderLayout.SOUTH);
        return sidebar;
    }

    private JButton navButton(String text, String page) {
        JButton button = new JButton(text);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(java.awt.Color.WHITE);
        button.setBackground(UiStyles.NAVY);
        button.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 12));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.addActionListener(event -> showPage(page));
        return button;
    }

    private void showPage(String page) {
        cardLayout.show(content, page);
        refreshDashboard();
        if (STUDENTS.equals(page)) {
            studentsPanel.refresh();
        } else if (ACADEMICS.equals(page)) {
            academicsPanel.refresh();
        }
    }

    private void refreshDashboard() {
        dashboardPanel.refresh();
    }
}
