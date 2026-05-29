package com.ssm.dao;

import com.ssm.po.TestTerm;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TestTermDao {
    List<TestTerm> findAll();
    TestTerm findById(@Param("id") Integer id);
    TestTerm findCurrent();
    int insert(TestTerm term);
    int update(TestTerm term);
    int deleteById(@Param("id") Integer id);
    int clearCurrentFlag();
}
