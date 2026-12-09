package edu.college.sms.ui;

import edu.college.sms.model.DashboardStats;
import edu.college.sms.service.DashboardService;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.RoundingMode;
import java.util.Map;

final class DashboardPanel extends JPanel {
    private final DashboardService dashboardService;
    private final JLabel totalValue = new JLabel("0");
    private final JLabel cgpaValue = new JLabel("0.00");
    private final DefaultTableModel departmentModel = new DefaultTableModel(
            new Object[]{"Department", "Students"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    DashboardPanel(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
        setLayout(new BorderLayout(0, 20));
        setBorder(BorderFactory.createEmptyBorder(28, 32, 30, 32));
        add(pageHeader(), BorderLayout.NORTH);

        JPanel main = new JPanel(new BorderLayout(0, 20));
        main.setOpaque(false);
        JPanel cards = new JPanel(new GridLayout(1, 2, 18, 0));
        cards.setOpaque(false);
        cards.add(metricCard("TOTAL STUDENTS", totalValue, "Registered student records"));
        cards.add(metricCard("AVERAGE CGPA", cgpaValue, "Across students with marks"));
        main.add(cards, BorderLayout.NORTH);

        JPanel departments = new JPanel(new BorderLayout(0, 12));
        departments.setBackground(Color.WHITE);
        departments.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiStyles.BORDER),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)));
        JLabel heading = new JLabel("Students by department");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 17));
        heading.setForeground(UiStyles.TEXT);
        JTable table = new JTable(departmentModel);
        table.setFillsViewportHeight(true);
        departments.add(heading, BorderLayout.NORTH);
        departments.add(new JScrollPane(table), BorderLayout.CENTER);
        main.add(departments, BorderLayout.CENTER);
        add(main, BorderLayout.CENTER);
    }

    void refresh() {
        DashboardStats stats = dashboardService.getStats();
        totalValue.setText(Long.toString(stats.totalStudents()));
        cgpaValue.setText(stats.averageCgpa().setScale(2, RoundingMode.HALF_UP).toPlainString());
        departmentModel.setRowCount(0);
        for (Map.Entry<String, Long> entry : stats.studentsByDepartment().entrySet()) {
            departmentModel.addRow(new Object[]{entry.getKey(), entry.getValue()});
        }
    }

    private JPanel pageHeader() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        JLabel title = new JLabel("Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 27));
        title.setForeground(UiStyles.TEXT);
        JLabel subtitle = new JLabel("A live overview of your college records");
        subtitle.setForeground(UiStyles.MUTED);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JPanel labels = new JPanel(new GridLayout(2, 1, 0, 4));
        labels.setOpaque(false);
        labels.add(title);
        labels.add(subtitle);
        panel.add(labels, BorderLayout.WEST);
        return panel;
    }

    private JPanel metricCard(String title, JLabel value, String caption) {
        JPanel card = new JPanel(new GridLayout(3, 1, 0, 7));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiStyles.BORDER),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)));
        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 11));
        heading.setForeground(UiStyles.MUTED);
        value.setFont(new Font("Segoe UI", Font.BOLD, 32));
        value.setForeground(UiStyles.BLUE);
        JLabel note = new JLabel(caption);
        note.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        note.setForeground(UiStyles.MUTED);
        card.add(heading);
        card.add(value);
        card.add(note);
        return card;
    }
}
