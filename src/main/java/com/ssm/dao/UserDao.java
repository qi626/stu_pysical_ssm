package com.ssm.dao;

import com.ssm.po.User;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface UserDao {
    User findByUsername(@Param("username") String username);
    User findById(@Param("id") Long id);
    List<User> findAll();
    int insert(User user);
    int update(User user);
    int updatePassword(@Param("username") String username, @Param("password") String password);
    int updateProfile(User user);
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    int deleteById(@Param("id") Long id);
    int countByUsername(@Param("username") String username);
}
