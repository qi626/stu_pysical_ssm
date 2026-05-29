package com.ssm.service;

import com.ssm.po.User;

import java.util.List;

public interface UserService {
    User login(String username, String password);
    boolean changePassword(String username, String oldPwd, String newPwd);
    User findByUsername(String username);

    // User management
    List<User> getAllUsers();
    User getUserById(Long id);
    User createUser(User user);
    void updateUser(User user);
    void setUserStatus(Long id, Integer status);
    int deleteUser(Long id);
}
