package com.ssm.service;

import com.ssm.po.TestScore;

import java.util.List;
import java.util.Map;

public interface TestScoreService {
    Map<String, Object> getEntryData(String testTerm, String className);
    boolean batchSave(String testTerm, String operator, List<Map<String, Object>> scores);
    boolean updateById(TestScore record);
    boolean updateStatus(Long id, Integer status);
    TestScore findById(Long id);
    Map<String, Object> findByPage(int page, int pageSize, String testTerm, String className,
                                   String stuNo, String itemCode);
    List<String> findDistinctTerms();
    Map<String, Object> importExcel(List<Map<String, Object>> rows, String operator);
    byte[] exportExcel(String testTerm, String className);
}
