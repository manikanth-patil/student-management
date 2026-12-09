package edu.college.sms.ui;

import edu.college.sms.exception.AppException;
import edu.college.sms.model.AcademicRecord;
import edu.college.sms.model.Student;
import edu.college.sms.model.Subject;
import edu.college.sms.service.AcademicService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.util.List;

final class AcademicsPanel extends JPanel {
    private final AcademicService academicService;
    private final Runnable onChange;
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Mark ID", "USN", "Student", "Subject", "Subject name", "Marks", "Percentage", "CGPA"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    AcademicsPanel(AcademicService academicService, Runnable onChange) {
        this.academicService = academicService;
        this.onChange = onChange;
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(28, 32, 30, 32));
        add(buildHeader(), BorderLayout.NORTH);
        add(buildTable(), BorderLayout.CENTER);
        refresh();
    }

    void refresh() {
        try {
            tableModel.setRowCount(0);
            for (AcademicRecord record : academicService.findRecords()) {
                tableModel.addRow(new Object[]{record.markId(), record.usn(), record.studentName(),
                        record.subjectCode(), record.subjectName(), record.marks(),
                        record.percentage(), record.cgpa()});
            }
        } catch (AppException exception) {
            showError(exception);
        }
    }

    private JPanel buildHeader() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setOpaque(false);
        JPanel labels = new JPanel(new GridLayout(2, 1, 0, 4));
        labels.setOpaque(false);
        JLabel title = new JLabel("Academic records");
        title.setFont(new Font("Segoe UI", Font.BOLD, 27));
        title.setForeground(UiStyles.TEXT);
        JLabel subtitle = new JLabel("Manage subjects and marks; percentage and CGPA update automatically");
        subtitle.setForeground(UiStyles.MUTED);
        labels.add(title);
        labels.add(subtitle);

        JPanel actions = new JPanel();
        actions.setOpaque(false);
        JButton subject = new JButton("Add subject");
        JButton add = new JButton("Add marks");
        JButton edit = new JButton("Update marks");
        JButton delete = new JButton("Delete record");
        UiStyles.styleButton(subject, false);
        UiStyles.styleButton(add, true);
        UiStyles.styleButton(edit, false);
        UiStyles.styleButton(delete, false);
        subject.addActionListener(event -> addSubject());
        add.addActionListener(event -> addMarks());
        edit.addActionListener(event -> updateMarks());
        delete.addActionListener(event -> deleteMarks());
        actions.add(subject);
        actions.add(add);
        actions.add(edit);
        actions.add(delete);
        panel.add(labels, BorderLayout.NORTH);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildTable() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createLineBorder(UiStyles.BORDER));
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void addSubject() {
        JTextField code = new JTextField(18);
        JTextField name = new JTextField(18);
        JTextField department = new JTextField(18);
        JTextField semester = new JTextField(18);
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Subject code *")); form.add(code);
        form.add(new JLabel("Subject name *")); form.add(name);
        form.add(new JLabel("Department *")); form.add(department);
        form.add(new JLabel("Semester (1-12) *")); form.add(semester);
        if (JOptionPane.showConfirmDialog(this, form, "Add subject",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            academicService.addSubject(new Subject(0, code.getText(), name.getText(),
                    department.getText(), Integer.parseInt(semester.getText().trim())));
            JOptionPane.showMessageDialog(this, "Subject added.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException exception) {
            JOptionPane.showMessageDialog(this, "Semester must be a whole number.", "Invalid subject",
                    JOptionPane.WARNING_MESSAGE);
        } catch (AppException exception) {
            showError(exception);
        }
    }

    private void addMarks() {
        List<Student> students = academicService.findStudents();
        List<Subject> subjects = academicService.findSubjects();
        if (students.isEmpty() || subjects.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Add at least one student and one subject before entering marks.",
                    "Academic setup required", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JComboBox<StudentChoice> studentChoice = new JComboBox<>();
        for (Student student : students) {
            studentChoice.addItem(new StudentChoice(student));
        }
        JComboBox<Subject> subjectChoice = new JComboBox<>(subjects.toArray(Subject[]::new));
        JTextField marks = new JTextField(16);
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Student")); form.add(studentChoice);
        form.add(new JLabel("Subject")); form.add(subjectChoice);
        form.add(new JLabel("Marks (0-100)")); form.add(marks);
        if (JOptionPane.showConfirmDialog(this, form, "Add marks",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            Student student = ((StudentChoice) studentChoice.getSelectedItem()).student();
            Subject subject = (Subject) subjectChoice.getSelectedItem();
            academicService.addMarks(student.id(), subject.id(), new BigDecimal(marks.getText().trim()));
            refresh();
            onChange.run();
        } catch (NumberFormatException exception) {
            JOptionPane.showMessageDialog(this, "Enter marks as a number from 0 to 100.",
                    "Invalid marks", JOptionPane.WARNING_MESSAGE);
        } catch (AppException exception) {
            showError(exception);
        }
    }

    private void updateMarks() {
        AcademicRecord record = selectedRecord();
        if (record == null) {
            return;
        }
        String input = JOptionPane.showInputDialog(this, "Marks from 0 to 100:", record.marks());
        if (input == null) {
            return;
        }
        try {
            academicService.updateMarks(record.markId(), new BigDecimal(input.trim()));
            refresh();
            onChange.run();
        } catch (NumberFormatException exception) {
            JOptionPane.showMessageDialog(this, "Enter marks as a number from 0 to 100.",
                    "Invalid marks", JOptionPane.WARNING_MESSAGE);
        } catch (AppException exception) {
            showError(exception);
        }
    }

    private void deleteMarks() {
        AcademicRecord record = selectedRecord();
        if (record == null) {
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Delete the selected marks record?",
                "Confirm deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            academicService.deleteMarks(record.markId());
            refresh();
            onChange.run();
        } catch (AppException exception) {
            showError(exception);
        }
    }

    private AcademicRecord selectedRecord() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Select an academic record first.",
                    "No record selected", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        long id = ((Number) tableModel.getValueAt(modelRow, 0)).longValue();
        return academicService.findRecords().stream()
                .filter(record -> record.markId() == id).findFirst().orElse(null);
    }

    private void showError(AppException exception) {
        JOptionPane.showMessageDialog(this, exception.getMessage(),
                "Unable to complete operation", JOptionPane.ERROR_MESSAGE);
    }

    private record StudentChoice(Student student) {
        @Override
        public String toString() {
            return student.usn() + " - " + student.fullName();
        }
    }
}
