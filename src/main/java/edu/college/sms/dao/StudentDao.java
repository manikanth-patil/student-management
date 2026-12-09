package edu.college.sms.dao;

import edu.college.sms.model.Student;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface StudentDao {
    Student save(Student student);

    void update(Student student);

    void delete(long id);

    Optional<Student> findByUsn(String usn);

    List<Student> findAll();

    List<Student> search(String query, String department);

    long count();

    Map<String, Long> countByDepartment();
}
