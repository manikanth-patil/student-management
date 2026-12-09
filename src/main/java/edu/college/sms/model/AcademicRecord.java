package edu.college.sms.model;

import java.math.BigDecimal;

public record AcademicRecord(
        long markId,
        long studentId,
        String usn,
        String studentName,
        long subjectId,
        String subjectCode,
        String subjectName,
        BigDecimal marks,
        BigDecimal percentage,
        BigDecimal cgpa
) {
}
