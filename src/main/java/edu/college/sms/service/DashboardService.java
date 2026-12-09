package edu.college.sms.service;

import edu.college.sms.dao.MarkDao;
import edu.college.sms.dao.StudentDao;
import edu.college.sms.model.DashboardStats;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

public final class DashboardService {
    private final StudentDao studentDao;
    private final MarkDao markDao;

    public DashboardService(StudentDao studentDao, MarkDao markDao) {
        this.studentDao = studentDao;
        this.markDao = markDao;
    }

    public DashboardStats getStats() {
        Map<Long, BigDecimal> cgpas = markDao.findCgpaByStudent();
        BigDecimal average = cgpas.values().stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (!cgpas.isEmpty()) {
            average = average.divide(BigDecimal.valueOf(cgpas.size()), 2, RoundingMode.HALF_UP);
        }
        return new DashboardStats(studentDao.count(), average, studentDao.countByDepartment());
    }
}
