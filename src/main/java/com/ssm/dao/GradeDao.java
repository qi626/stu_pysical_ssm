package com.ssm.dao;

import com.ssm.po.Grade;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface GradeDao {
    List<Grade> findAll(@Param("sortBy") String sortBy);
    Grade findById(@Param("id") Integer id);
    Grade findByName(@Param("name") String name);
    int insert(Grade grade);
    int update(Grade grade);
    int deleteById(@Param("id") Integer id);
}
