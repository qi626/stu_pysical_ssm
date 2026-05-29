package com.ssm.service;

import com.ssm.po.StuInfo;

import java.util.List;
import java.util.Map;

public interface StuInfoService {
    boolean save(StuInfo stuInfo);
    boolean removeByStuNo(String stuNo);
    boolean updateByStuNo(StuInfo stuInfo);
    StuInfo findByStuNo(String stuNo);
    List<StuInfo> findAll();

    // Pagination
    Map<String, Object> findByPage(int page, int pageSize, String keyword, String className, String department);

    // Batch import
    int insertBatch(List<StuInfo> list);

    // Filter options
    List<String> findDistinctClasses();
    List<String> findDistinctDepartments();
}
