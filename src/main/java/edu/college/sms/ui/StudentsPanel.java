package edu.college.sms.ui;

import edu.college.sms.exception.AppException;
import edu.college.sms.model.Student;
import edu.college.sms.model.StudentSort;
import edu.college.sms.service.StudentService;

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
import java.time.LocalDate;
import java.util.List;
import java.util.TreeSet;

final class StudentsPanel extends JPanel {
    private final StudentService studentService;
    private final Runnable onChange;
    private final JTextField searchField = new JTextField(18);
    private final JComboBox<String> departmentFilter = new JComboBox<>();
    private final JComboBox<String> sortFilter = new JComboBox<>(
            new String[]{"Name A-Z", "USN", "CGPA low-high", "CGPA high-low"});
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "USN", "Student name", "Email", "Department", "Semester", "Birth date", "Phone"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    StudentsPanel(StudentService studentService, Runnable onChange) {
        this.studentService = studentService;
        this.onChange = onChange;
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(28, 32, 30, 32));
        add(buildHeader(), BorderLayout.NORTH);
        add(buildTableArea(), BorderLayout.CENTER);
        refresh();
    }

    void refresh() {
        refreshDepartments();
        applySearch();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(0, 14));
        header.setOpaque(false);
        JLabel title = new JLabel("Student management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 27));
        title.setForeground(UiStyles.TEXT);
        JLabel subtitle = new JLabel("Create, update, search and organize student records");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(UiStyles.MUTED);
        JPanel heading = new JPanel(new GridLayout(2, 1, 0, 4));
        heading.setOpaque(false);
        heading.add(title);
        heading.add(subtitle);

        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setOpaque(false);
        JPanel filters = new JPanel();
        filters.setOpaque(false);
        UiStyles.styleInput(searchField);
        searchField.setToolTipText("Search by USN or student name");
        searchField.addActionListener(event -> applySearch());
        departmentFilter.addActionListener(event -> applySearch());
        sortFilter.addActionListener(event -> applySearch());
        filters.add(new JLabel("Search"));
        filters.add(searchField);
        filters.add(departmentFilter);
        filters.add(sortFilter);

        JPanel actions = new JPanel();
        actions.setOpaque(false);
        JButton add = new JButton("Add student");
        JButton edit = new JButton("Edit");
        JButton delete = new JButton("Delete");
        UiStyles.styleButton(add, true);
        UiStyles.styleButton(edit, false);
        UiStyles.styleButton(delete, false);
        add.addActionListener(event -> showStudentForm(null));
        edit.addActionListener(event -> editSelected());
        delete.addActionListener(event -> deleteSelected());
        actions.add(add);
        actions.add(edit);
        actions.add(delete);
        toolbar.add(filters, BorderLayout.WEST);
        toolbar.add(actions, BorderLayout.EAST);
        header.add(heading, BorderLayout.NORTH);
        header.add(toolbar, BorderLayout.SOUTH);
        return header;
    }

    private JPanel buildTableArea() {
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

    private void refreshDepartments() {
        String selected = (String) departmentFilter.getSelectedItem();
        List<Student> students = studentService.findAll();
        TreeSet<String> departments = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        students.stream().map(Student::department).forEach(departments::add);
        departmentFilter.removeAllItems();
        departmentFilter.addItem("All departments");
        for (String department : departments) {
            departmentFilter.addItem(department);
        }
        if (selected != null) {
            for (int index = 0; index < departmentFilter.getItemCount(); index++) {
                if (departmentFilter.getItemAt(index).equalsIgnoreCase(selected)) {
                    departmentFilter.setSelectedIndex(index);
                    break;
                }
            }
        }
    }

    private void applySearch() {
        if (departmentFilter.getItemCount() == 0) {
            return;
        }
        String selectedDepartment = (String) departmentFilter.getSelectedItem();
        String department = selectedDepartment == null || selectedDepartment.equals("All departments")
                ? "" : selectedDepartment;
        int selectedSort = sortFilter.getSelectedIndex();
        StudentSort sort = selectedSort == 1 ? StudentSort.USN
                : selectedSort >= 2 ? StudentSort.CGPA : StudentSort.NAME;
        boolean ascending = selectedSort != 3;
        try {
            List<Student> students = studentService.search(searchField.getText(), department, sort, ascending);
            tableModel.setRowCount(0);
            for (Student student : students) {
                tableModel.addRow(new Object[]{student.id(), student.usn(), student.fullName(),
                        student.email() == null ? "" : student.email(), student.department(), student.semester(),
                        student.birthDate() == null ? "" : student.birthDate(), student.phone() == null ? "" : student.phone()});
            }
        } catch (AppException exception) {
            showError(exception);
        }
    }

    private void showStudentForm(Student existing) {
        JTextField usn = new JTextField(existing == null ? "" : existing.usn(), 20);
        JTextField name = new JTextField(existing == null ? "" : existing.fullName(), 20);
        JTextField email = new JTextField(existing == null ? "" : safe(existing.email()), 20);
        JTextField department = new JTextField(existing == null ? "" : existing.department(), 20);
        JTextField semester = new JTextField(existing == null ? "" : Integer.toString(existing.semester()), 20);
        JTextField birthDate = new JTextField(existing == null || existing.birthDate() == null
                ? "" : existing.birthDate().toString(), 20);
        JTextField phone = new JTextField(existing == null ? "" : safe(existing.phone()), 20);
        JPanel form = new JPanel(new GridLayout(0, 2, 9, 8));
        form.add(new JLabel("USN *")); form.add(usn);
        form.add(new JLabel("Full name *")); form.add(name);
        form.add(new JLabel("Email")); form.add(email);
        form.add(new JLabel("Department *")); form.add(department);
        form.add(new JLabel("Semester (1-12) *")); form.add(semester);
        form.add(new JLabel("Birth date (YYYY-MM-DD)")); form.add(birthDate);
        form.add(new JLabel("Phone")); form.add(phone);

        while (true) {
            int choice = JOptionPane.showConfirmDialog(this, form,
                    existing == null ? "Add student" : "Edit student",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (choice != JOptionPane.OK_OPTION) {
                return;
            }
            try {
                int term = Integer.parseInt(semester.getText().trim());
                LocalDate date = birthDate.getText().isBlank() ? null : LocalDate.parse(birthDate.getText().trim());
                Student student = new Student(existing == null ? 0 : existing.id(), usn.getText(), name.getText(),
                        email.getText(), department.getText(), term, date, phone.getText());
                if (existing == null) {
                    studentService.create(student);
                } else {
                    studentService.update(student);
                }
                refresh();
                onChange.run();
                return;
            } catch (NumberFormatException exception) {
                JOptionPane.showMessageDialog(this, "Semester must be a whole number.", "Invalid student details",
                        JOptionPane.WARNING_MESSAGE);
            } catch (java.time.format.DateTimeParseException exception) {
                JOptionPane.showMessageDialog(this, "Birth date must use YYYY-MM-DD.", "Invalid student details",
                        JOptionPane.WARNING_MESSAGE);
            } catch (AppException exception) {
                showError(exception);
            }
        }
    }

    private void editSelected() {
        Student student = selectedStudent();
        if (student != null) {
            showStudentForm(student);
        }
    }

    private void deleteSelected() {
        Student student = selectedStudent();
        if (student == null) {
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete " + student.fullName() + " (" + student.usn() + ")? Their marks will also be removed.",
                "Confirm student deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            try {
                studentService.delete(student.id());
                refresh();
                onChange.run();
            } catch (AppException exception) {
                showError(exception);
            }
        }
    }

    private Student selectedStudent() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a student first.", "No student selected",
                    JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        int row = table.convertRowIndexToModel(viewRow);
        long id = ((Number) tableModel.getValueAt(row, 0)).longValue();
        return studentService.findAll().stream().filter(student -> student.id() == id).findFirst().orElse(null);
    }

    private void showError(AppException exception) {
        JOptionPane.showMessageDialog(this, exception.getMessage(), "Unable to complete operation",
                JOptionPane.ERROR_MESSAGE);
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}
