package edu.college.sms;

import edu.college.sms.dao.JdbcMarkDao;
import edu.college.sms.dao.JdbcStudentDao;
import edu.college.sms.dao.JdbcSubjectDao;
import edu.college.sms.exception.DuplicateUsnException;
import edu.college.sms.exception.ValidationException;
import edu.college.sms.model.Student;
import edu.college.sms.model.StudentSort;
import edu.college.sms.model.Subject;
import edu.college.sms.service.AcademicService;
import edu.college.sms.service.StudentService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StudentServiceTest extends JdbcTestSupport {
    @Test
    void createsSearchesUpdatesAndDeletesStudentsAndRejectsDuplicateUsn() {
        StudentService service = studentService();
        Student first = service.create(student("1ab20cs001", "Asha Rao", "CSE", 5));

        assertEquals("1AB20CS001", first.usn());
        assertTrue(service.findByUsn("1ab20cs001").isPresent());
        assertEquals(1, service.search("asha", "", StudentSort.NAME, true).size());
        assertEquals(1, service.search("1ab20cs001", "", StudentSort.USN, true).size());
        assertThrows(DuplicateUsnException.class,
                () -> service.create(student("1AB20CS001", "Other Student", "CSE", 5)));
        assertThrows(ValidationException.class,
                () -> service.create(student("1AB20CS002", "Invalid", "CSE", 0)));

        Student updated = new Student(first.id(), first.usn(), "Asha N Rao", first.email(),
                "ISE", 6, first.birthDate(), first.phone());
        service.update(updated);
        assertEquals("Asha N Rao", service.findByUsn(first.usn()).orElseThrow().fullName());
        assertEquals(0, service.search("", "CSE", StudentSort.USN, true).size());

        service.delete(first.id());
        assertFalse(service.findByUsn(first.usn()).isPresent());
    }

    @Test
    void sortsFilteredStudentsByCalculatedCgpa() {
        JdbcStudentDao students = new JdbcStudentDao(database);
        JdbcSubjectDao subjects = new JdbcSubjectDao(database);
        JdbcMarkDao marks = new JdbcMarkDao(database);
        StudentService service = new StudentService(students, marks);
        AcademicService academics = new AcademicService(marks, subjects, students);
        Student high = service.create(student("1AB20CS010", "High CGPA", "CSE", 5));
        Student low = service.create(student("1AB20IS011", "Low CGPA", "ISE", 5));
        Subject highSubject = academics.addSubject(new Subject(0, "CSE501", "Algorithms", "CSE", 5));
        Subject lowSubject = academics.addSubject(new Subject(0, "ISE501", "Networks", "ISE", 5));
        academics.addMarks(high.id(), highSubject.id(), BigDecimal.valueOf(95));
        academics.addMarks(low.id(), lowSubject.id(), BigDecimal.valueOf(65));

        List<Student> sorted = service.search("", "", StudentSort.CGPA, false);

        assertEquals(List.of(high.id(), low.id()), sorted.stream().map(Student::id).toList());
        assertEquals(1, service.search("", "CSE", StudentSort.NAME, true).size());
    }

    private StudentService studentService() {
        return new StudentService(new JdbcStudentDao(database), new JdbcMarkDao(database));
    }

    private static Student student(String usn, String name, String department, int semester) {
        return new Student(0, usn, name, null, department, semester, LocalDate.of(2005, 1, 1), null);
    }
}
