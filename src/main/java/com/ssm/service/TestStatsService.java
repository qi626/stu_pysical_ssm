package com.ssm.service;

import java.util.List;
import java.util.Map;

public interface TestStatsService {

    Map<String, Object> query(int page, int pageSize,
                              String testTerm, String className, String department,
                              String stuNo, String itemCode, String gradeLabel,
                              String startDate, String endDate);

    List<Map<String, Object>> findStudentArchive(String stuNo);

    List<Map<String, Object>> findClassItemStats(String testTerm, String className);

    List<Map<String, Object>> findRanking(String testTerm, String className, String itemCode);

    List<Map<String, Object>> findFailingStudents(String testTerm, String className);
}
