package edu.college.sms.service;

import edu.college.sms.dao.MarkDao;
import edu.college.sms.dao.StudentDao;
import edu.college.sms.dao.SubjectDao;
import edu.college.sms.exception.ValidationException;
import edu.college.sms.model.AcademicRecord;
import edu.college.sms.model.Student;
import edu.college.sms.model.Subject;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

public final class AcademicService {
    private final MarkDao markDao;
    private final SubjectDao subjectDao;
    private final StudentDao studentDao;

    public AcademicService(MarkDao markDao, SubjectDao subjectDao, StudentDao studentDao) {
        this.markDao = markDao;
        this.subjectDao = subjectDao;
        this.studentDao = studentDao;
    }

    public long addMarks(long studentId, long subjectId, BigDecimal marks) {
        validateMarks(marks);
        if (studentId <= 0 || subjectId <= 0) {
            throw new ValidationException("Select both a student and a subject.");
        }
        return markDao.save(studentId, subjectId, marks);
    }

    public void updateMarks(long markId, BigDecimal marks) {
        validateMarks(marks);
        if (markId <= 0) {
            throw new ValidationException("Select an academic record to update.");
        }
        markDao.update(markId, marks);
    }

    public void deleteMarks(long markId) {
        if (markId <= 0) {
            throw new ValidationException("Select an academic record to delete.");
        }
        markDao.delete(markId);
    }

    public Subject addSubject(Subject subject) {
        if (subject == null || subject.subjectCode() == null || subject.subjectCode().isBlank()
                || subject.subjectName() == null || subject.subjectName().isBlank()
                || subject.department() == null || subject.department().isBlank()) {
            throw new ValidationException("Subject code, name, and department are required.");
        }
        if (subject.subjectCode().trim().length() > 20 || subject.subjectName().trim().length() > 120) {
            throw new ValidationException("Subject code or name exceeds the allowed length.");
        }
        if (subject.semester() < 1 || subject.semester() > 12) {
            throw new ValidationException("Semester must be between 1 and 12.");
        }
        return subjectDao.save(new Subject(0, subject.subjectCode().trim().toUpperCase(Locale.ROOT),
                subject.subjectName().trim(), subject.department().trim(), subject.semester()));
    }

    public List<Subject> findSubjects() {
        return subjectDao.findAll();
    }

    public List<Student> findStudents() {
        return studentDao.findAll();
    }

    public List<AcademicRecord> findRecords() {
        return markDao.findAll();
    }

    public static void validateMarks(BigDecimal marks) {
        if (marks == null || marks.compareTo(BigDecimal.ZERO) < 0
                || marks.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new ValidationException("Marks must be a number from 0 to 100.");
        }
    }

    public static int gradePoints(BigDecimal marks) {
        validateMarks(marks);
        int score = marks.intValue();
        if (score >= 90) return 10;
        if (score >= 80) return 9;
        if (score >= 70) return 8;
        if (score >= 60) return 7;
        if (score >= 50) return 6;
        if (score >= 40) return 5;
        return 0;
    }
}
