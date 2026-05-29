package com.ssm.dao;

import com.ssm.po.TestItemStandard;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TestItemStandardDao {
    int insert(TestItemStandard standard);
    int insertBatch(@Param("list") List<TestItemStandard> list);
    int updateById(TestItemStandard standard);
    int deleteById(@Param("id") Long id);
    int deleteByItemCode(@Param("itemCode") String itemCode);
    List<TestItemStandard> findByItemCode(@Param("itemCode") String itemCode);
    List<TestItemStandard> findByItemCodeAndGender(
            @Param("itemCode") String itemCode,
            @Param("gender") String gender);
}
