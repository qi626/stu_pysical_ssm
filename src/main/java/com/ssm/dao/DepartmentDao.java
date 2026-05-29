package com.ssm.dao;

import com.ssm.po.Department;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface DepartmentDao {
    List<Department> findAll(@Param("sortBy") String sortBy);
    Department findById(@Param("id") Integer id);
    Department findByName(@Param("name") String name);
    int insert(Department department);
    int update(Department department);
    int deleteById(@Param("id") Integer id);
}
