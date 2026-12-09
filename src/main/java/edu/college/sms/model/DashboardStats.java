package edu.college.sms.model;

import java.math.BigDecimal;
import java.util.Map;

public record DashboardStats(
        long totalStudents,
        BigDecimal averageCgpa,
        Map<String, Long> studentsByDepartment
) {
}
