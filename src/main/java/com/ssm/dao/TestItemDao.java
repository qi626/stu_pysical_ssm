package com.ssm.dao;

import com.ssm.po.TestItem;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TestItemDao {
    int insert(TestItem item);
    int updateById(TestItem item);
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    int deleteById(@Param("id") Long id);
    TestItem findById(@Param("id") Long id);
    TestItem findByItemCode(@Param("itemCode") String itemCode);
    List<TestItem> findByPage(
            @Param("offset") int offset,
            @Param("pageSize") int pageSize,
            @Param("keyword") String keyword,
            @Param("category") String category,
            @Param("status") Integer status);
    long countByFilters(
            @Param("keyword") String keyword,
            @Param("category") String category,
            @Param("status") Integer status);
    List<String> findDistinctCategories();
    List<TestItem> findAll();
}
