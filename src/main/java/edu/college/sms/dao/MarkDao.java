package edu.college.sms.dao;

import edu.college.sms.model.AcademicRecord;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface MarkDao {
    long save(long studentId, long subjectId, BigDecimal marks);

    void update(long markId, BigDecimal marks);

    void delete(long markId);

    List<AcademicRecord> findAll();

    Map<Long, BigDecimal> findCgpaByStudent();
}
