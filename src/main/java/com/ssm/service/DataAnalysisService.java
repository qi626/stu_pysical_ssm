package com.ssm.service;

import java.util.List;
import java.util.Map;

public interface DataAnalysisService {
    List<Map<String, Object>> findScoreDistribution(String testTerm, String className);

    List<Map<String, Object>> findItemAverages(String testTerm, String className);

    List<Map<String, Object>> findHistoricalTrend(String className);

    Map<String, Object> findOverallStats(String testTerm, String className);

    byte[] generateReportExcel(String testTerm, String className);
}
