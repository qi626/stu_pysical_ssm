package com.ssm.dao;

import com.ssm.po.StuInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface StuInfoDao {
    int insert(StuInfo stuInfo);
    int insertBatch(@Param("list") List<StuInfo> list);
    int deleteByStuNo(@Param("stuNo") String stuNo);
    int updateByStuNo(StuInfo stuInfo);
    StuInfo findByStuNo(@Param("stuNo") String stuNo);
    List<StuInfo> findAll();

    // Pagination
    List<StuInfo> findByPage(@Param("offset") int offset,
                             @Param("pageSize") int pageSize,
                             @Param("keyword") String keyword,
                             @Param("className") String className,
                             @Param("department") String department);
    long countByFilters(@Param("keyword") String keyword,
                        @Param("className") String className,
                        @Param("department") String department);

    // Filter options
    List<String> findDistinctClasses();
    List<String> findDistinctDepartments();
    List<StuInfo> findByClassName(@Param("className") String className);
}
