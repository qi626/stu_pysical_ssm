package com.ssm.controller;

import com.ssm.dto.ApiResponse;
import com.ssm.po.User;
import com.ssm.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserManageController {

    @Autowired
    private UserService userService;

    private User checkAdmin(HttpSession session) {
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null || !"ADMIN".equals(loginUser.getRole())) {
            return null;
        }
        return loginUser;
    }

    @GetMapping
    public ApiResponse<List<User>> listUsers(HttpSession session) {
        if (checkAdmin(session) == null) {
            return ApiResponse.fail(403, "无权访问");
        }
        return ApiResponse.success("", userService.getAllUsers());
    }

    @GetMapping("/{id}")
    public ApiResponse<User> getUser(@PathVariable Long id, HttpSession session) {
        if (checkAdmin(session) == null) {
            return ApiResponse.fail(403, "无权访问");
        }
        User user = userService.getUserById(id);
        if (user == null) return ApiResponse.fail(404, "用户不存在");
        return ApiResponse.success("", user);
    }

    @PostMapping
    public ApiResponse<User> createUser(@RequestBody User user, HttpSession session) {
        if (checkAdmin(session) == null) {
            return ApiResponse.fail(403, "无权访问");
        }
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            return ApiResponse.fail("用户名不能为空");
        }
        if (user.getPassword() == null || user.getPassword().length() < 6) {
            return ApiResponse.fail("密码至少6位");
        }
        if (user.getNickname() == null || user.getNickname().trim().isEmpty()) {
            return ApiResponse.fail("昵称不能为空");
        }
        if (user.getRole() == null || user.getRole().trim().isEmpty()) {
            return ApiResponse.fail("请选择角色");
        }
        try {
            userService.createUser(user);
            return ApiResponse.success("添加成功", user);
        } catch (RuntimeException e) {
            return ApiResponse.fail(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ApiResponse<User> updateUser(@PathVariable Long id, @RequestBody User user, HttpSession session) {
        if (checkAdmin(session) == null) {
            return ApiResponse.fail(403, "无权访问");
        }
        User existing = userService.getUserById(id);
        if (existing == null) return ApiResponse.fail(404, "用户不存在");
        user.setId(id);
        userService.updateUser(user);
        return ApiResponse.success("更新成功", user);
    }

    @PutMapping("/{id}/status")
    public ApiResponse<Void> setStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body,
                                       HttpSession session) {
        User loginUser = checkAdmin(session);
        if (loginUser == null) {
            return ApiResponse.fail(403, "无权访问");
        }
        if (loginUser.getId().equals(id)) {
            return ApiResponse.fail("不能禁用自己");
        }
        Integer status = body.get("status");
        if (status == null || (status != 0 && status != 1)) {
            return ApiResponse.fail("状态值无效");
        }
        userService.setUserStatus(id, status);
        return ApiResponse.success(status == 1 ? "已启用" : "已禁用");
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteUser(@PathVariable Long id, HttpSession session) {
        User loginUser = checkAdmin(session);
        if (loginUser == null) {
            return ApiResponse.fail(403, "无权访问");
        }
        if (loginUser.getId().equals(id)) {
            return ApiResponse.fail("不能删除自己");
        }
        int n = userService.deleteUser(id);
        if (n == 0) return ApiResponse.fail(404, "用户不存在");
        return ApiResponse.success("删除成功");
    }
}
