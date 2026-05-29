package com.ssm.dao;

import com.ssm.po.LoginLog;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface LoginLogDao {
    int insert(LoginLog log);
    List<LoginLog> findByUsername(@Param("username") String username);
    List<LoginLog> findAll();
    List<LoginLog> findByPage(@Param("offset") int offset, @Param("pageSize") int pageSize,
                              @Param("username") String username,
                              @Param("status") String status);
    long countByFilters(@Param("username") String username,
                        @Param("status") String status);
}
