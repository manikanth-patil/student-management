package edu.college.sms.service;

import edu.college.sms.dao.MarkDao;
import edu.college.sms.dao.StudentDao;
import edu.college.sms.exception.DuplicateUsnException;
import edu.college.sms.exception.ValidationException;
import edu.college.sms.model.Student;
import edu.college.sms.model.StudentSort;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public final class StudentService {
    private final StudentDao studentDao;
    private final MarkDao markDao;

    public StudentService(StudentDao studentDao, MarkDao markDao) {
        this.studentDao = studentDao;
        this.markDao = markDao;
    }

    public Student create(Student student) {
        validate(student);
        String usn = normalizeUsn(student.usn());
        if (studentDao.findByUsn(usn).isPresent()) {
            throw new DuplicateUsnException(usn);
        }
        return studentDao.save(withUsn(student, usn));
    }

    public void update(Student student) {
        validate(student);
        String usn = normalizeUsn(student.usn());
        Optional<Student> matching = studentDao.findByUsn(usn);
        if (matching.isPresent() && matching.get().id() != student.id()) {
            throw new DuplicateUsnException(usn);
        }
        studentDao.update(withUsn(student, usn));
    }

    public void delete(long id) {
        if (id <= 0) {
            throw new ValidationException("Select a student to delete.");
        }
        studentDao.delete(id);
    }

    public Optional<Student> findByUsn(String usn) {
        if (usn == null || usn.isBlank()) {
            throw new ValidationException("Enter a USN to search.");
        }
        return studentDao.findByUsn(normalizeUsn(usn));
    }

    public List<Student> findAll() {
        return studentDao.findAll();
    }

    public List<Student> search(String query, String department, StudentSort sort, boolean ascending) {
        List<Student> students = studentDao.search(query, department);
        Comparator<Student> comparator;
        if (sort == StudentSort.CGPA) {
            Map<Long, BigDecimal> cgpas = markDao.findCgpaByStudent();
            comparator = Comparator.comparing(student -> cgpas.getOrDefault(student.id(), BigDecimal.ZERO));
        } else if (sort == StudentSort.USN) {
            comparator = Comparator.comparing(Student::usn, String.CASE_INSENSITIVE_ORDER);
        } else {
            comparator = Comparator.comparing(Student::fullName, String.CASE_INSENSITIVE_ORDER);
        }
        if (!ascending) {
            comparator = comparator.reversed();
        }
        students.sort(comparator.thenComparing(Student::usn, String.CASE_INSENSITIVE_ORDER));
        return students;
    }

    private static void validate(Student student) {
        if (student == null) {
            throw new ValidationException("Student details are required.");
        }
        if (student.usn() == null || student.usn().isBlank() || student.usn().trim().length() > 30) {
            throw new ValidationException("USN is required and must be 30 characters or fewer.");
        }
        if (student.fullName() == null || student.fullName().isBlank() || student.fullName().trim().length() > 120) {
            throw new ValidationException("Student name is required and must be 120 characters or fewer.");
        }
        if (student.department() == null || student.department().isBlank()
                || student.department().trim().length() > 100) {
            throw new ValidationException("Department is required and must be 100 characters or fewer.");
        }
        if (student.semester() < 1 || student.semester() > 12) {
            throw new ValidationException("Semester must be between 1 and 12.");
        }
        if (student.email() != null && !student.email().isBlank()
                && !student.email().trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new ValidationException("Enter a valid email address.");
        }
        if (student.birthDate() != null && student.birthDate().isAfter(LocalDate.now())) {
            throw new ValidationException("Birth date cannot be in the future.");
        }
    }

    private static String normalizeUsn(String usn) {
        return usn.trim().toUpperCase(Locale.ROOT);
    }

    private static Student withUsn(Student student, String usn) {
        return new Student(student.id(), usn, student.fullName().trim(),
                blankToNull(student.email()), student.department().trim(), student.semester(),
                student.birthDate(), blankToNull(student.phone()));
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
