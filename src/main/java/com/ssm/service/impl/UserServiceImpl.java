package com.ssm.service.impl;

import com.ssm.dao.UserDao;
import com.ssm.po.User;
import com.ssm.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserDao userDao;

    @Override
    public User login(String username, String password) {
        User user = userDao.findByUsername(username);
        if (user == null) {
            return null;
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            return null;
        }
        if (!BCrypt.checkpw(password, user.getPassword())) {
            return null;
        }
        return user;
    }

    @Override
    public boolean changePassword(String username, String oldPwd, String newPwd) {
        User user = userDao.findByUsername(username);
        if (user == null) {
            return false;
        }
        if (!BCrypt.checkpw(oldPwd, user.getPassword())) {
            return false;
        }
        String encoded = BCrypt.hashpw(newPwd, BCrypt.gensalt());
        return userDao.updatePassword(username, encoded) > 0;
    }

    @Override
    public User findByUsername(String username) {
        return userDao.findByUsername(username);
    }

    // ── User management ──

    @Override
    public List<User> getAllUsers() {
        return userDao.findAll();
    }

    @Override
    public User getUserById(Long id) {
        return userDao.findById(id);
    }

    @Override
    @Transactional
    public User createUser(User user) {
        if (userDao.countByUsername(user.getUsername()) > 0) {
            throw new RuntimeException("用户名已存在");
        }
        String encoded = BCrypt.hashpw(user.getPassword(), BCrypt.gensalt());
        user.setPassword(encoded);
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        userDao.insert(user);
        return user;
    }

    @Override
    @Transactional
    public void updateUser(User user) {
        userDao.update(user);
    }

    @Override
    @Transactional
    public void setUserStatus(Long id, Integer status) {
        userDao.updateStatus(id, status);
    }

    @Override
    @Transactional
    public int deleteUser(Long id) {
        return userDao.deleteById(id);
    }
}
