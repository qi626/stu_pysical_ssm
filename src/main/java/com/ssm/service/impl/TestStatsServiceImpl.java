package com.ssm.service.impl;

import com.ssm.dao.TestScoreDao;
import com.ssm.service.TestStatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class TestStatsServiceImpl implements TestStatsService {

    @Autowired
    private TestScoreDao testScoreDao;

    @Override
    public Map<String, Object> query(int page, int pageSize,
                                      String testTerm, String className, String department,
                                      String stuNo, String itemCode, String gradeLabel,
                                      String startDate, String endDate) {
        int offset = (page - 1) * pageSize;
        List<Map<String, Object>> records = testScoreDao.findStatsByPage(
                offset, pageSize, testTerm, className, department,
                stuNo, itemCode, gradeLabel, startDate, endDate);
        long total = testScoreDao.countStatsByFilters(
                testTerm, className, department,
                stuNo, itemCode, gradeLabel, startDate, endDate);
        Map<String, Object> result = new HashMap<>();
        result.put("records", records);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);
        return result;
    }

    @Override
    public List<Map<String, Object>> findStudentArchive(String stuNo) {
        return testScoreDao.findStudentArchive(stuNo);
    }

    @Override
    public List<Map<String, Object>> findClassItemStats(String testTerm, String className) {
        return testScoreDao.findClassItemStats(testTerm, className);
    }

    @Override
    public List<Map<String, Object>> findRanking(String testTerm, String className, String itemCode) {
        return testScoreDao.findRanking(testTerm, className, itemCode);
    }

    @Override
    public List<Map<String, Object>> findFailingStudents(String testTerm, String className) {
        return testScoreDao.findFailingStudents(testTerm, className);
    }
}
