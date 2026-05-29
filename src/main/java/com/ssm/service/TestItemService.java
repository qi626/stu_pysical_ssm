package com.ssm.service;

import com.ssm.po.TestItem;
import com.ssm.po.TestItemStandard;

import java.util.List;
import java.util.Map;

public interface TestItemService {
    boolean save(TestItem item);
    boolean updateById(TestItem item);
    boolean updateStatus(Long id, Integer status);
    boolean deleteById(Long id);
    TestItem findById(Long id);

    Map<String, Object> findByPage(int page, int pageSize, String keyword, String category, Integer status);
    List<String> findDistinctCategories();

    // Standards
    List<TestItemStandard> findStandards(String itemCode);
    void saveStandards(String itemCode, List<TestItemStandard> list);
}
