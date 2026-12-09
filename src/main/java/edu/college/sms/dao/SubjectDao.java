package edu.college.sms.dao;

import edu.college.sms.model.Subject;

import java.util.List;

public interface SubjectDao {
    Subject save(Subject subject);

    List<Subject> findAll();
}
