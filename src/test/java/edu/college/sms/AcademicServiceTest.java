package edu.college.sms;

import edu.college.sms.dao.JdbcMarkDao;
import edu.college.sms.dao.JdbcStudentDao;
import edu.college.sms.dao.JdbcSubjectDao;
import edu.college.sms.exception.ValidationException;
import edu.college.sms.model.AcademicRecord;
import edu.college.sms.model.Student;
import edu.college.sms.model.Subject;
import edu.college.sms.service.AcademicService;
import edu.college.sms.service.StudentService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AcademicServiceTest extends JdbcTestSupport {
    @Test
    void createsUpdatesAndDeletesMarksAndCalculatesAcademicSummaries() {
        JdbcStudentDao studentDao = new JdbcStudentDao(database);
        JdbcSubjectDao subjectDao = new JdbcSubjectDao(database);
        JdbcMarkDao markDao = new JdbcMarkDao(database);
        Student student = new StudentService(studentDao, markDao).create(
                new Student(0, "1AB20CS001", "Test Student", null, "CSE", 5,
                        LocalDate.of(2005, 1, 1), null));
        AcademicService service = new AcademicService(markDao, subjectDao, studentDao);
        Subject subject = service.addSubject(new Subject(0, "CS501", "Databases", "CSE", 5));
        long markId = service.addMarks(student.id(), subject.id(), BigDecimal.valueOf(91));

        AcademicRecord record = service.findRecords().getFirst();
        assertEquals(new BigDecimal("91.00"), record.percentage());
        assertEquals(new BigDecimal("10.00"), record.cgpa());

        service.updateMarks(markId, BigDecimal.valueOf(72));
        assertEquals(new BigDecimal("72.00"), service.findRecords().getFirst().percentage());
        assertEquals(new BigDecimal("8.00"), service.findRecords().getFirst().cgpa());
        assertThrows(ValidationException.class,
                () -> service.addMarks(student.id(), subject.id(), BigDecimal.valueOf(50)));

        service.deleteMarks(markId);
        assertEquals(List.of(), service.findRecords());
    }

    @Test
    void rejectsMarksOutsideInclusiveZeroToOneHundredRange() {
        assertThrows(ValidationException.class,
                () -> AcademicService.validateMarks(BigDecimal.valueOf(-0.01)));
        assertThrows(ValidationException.class,
                () -> AcademicService.validateMarks(BigDecimal.valueOf(100.01)));
        assertThrows(ValidationException.class, () -> AcademicService.validateMarks(null));
        assertEquals(0, AcademicService.gradePoints(BigDecimal.valueOf(39.99)));
        assertEquals(5, AcademicService.gradePoints(BigDecimal.valueOf(40)));
        assertEquals(10, AcademicService.gradePoints(BigDecimal.valueOf(90)));
    }
}
