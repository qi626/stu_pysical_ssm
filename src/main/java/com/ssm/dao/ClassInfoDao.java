package com.ssm.dao;

import com.ssm.po.ClassInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ClassInfoDao {
    List<ClassInfo> findAll(@Param("sortBy") String sortBy);
    ClassInfo findById(@Param("id") Integer id);
    ClassInfo findByName(@Param("name") String name);
    List<ClassInfo> findByDepartment(@Param("departmentName") String departmentName);
    List<ClassInfo> findByGrade(@Param("gradeName") String gradeName);
    List<ClassInfo> findByDeptAndGrade(@Param("departmentName") String departmentName,
                                       @Param("gradeName") String gradeName);
    int insert(ClassInfo classInfo);
    int update(ClassInfo classInfo);
    int updateOrder(@Param("id") Integer id, @Param("classOrder") Integer classOrder);
    int deleteById(@Param("id") Integer id);

    // student count per class
    List<ClassInfo> findAllWithStudentCount();
    int countStudentsByClass(@Param("className") String className);
}
