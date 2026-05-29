package com.ssm.controller;

import com.ssm.dto.ApiResponse;
import com.ssm.po.LoginLog;
import com.ssm.po.User;
import com.ssm.service.UserService;
import com.ssm.dao.LoginLogDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private LoginLogDao loginLogDao;

    @PostMapping("/login")
    public ApiResponse<Map<String, Object>> login(@RequestBody Map<String, String> params,
                                                  HttpServletRequest request, HttpSession session) {
        String username = params.get("username");
        String password = params.get("password");

        if (username == null || password == null) {
            return ApiResponse.fail(400, "用户名和密码不能为空");
        }

        User user = userService.login(username, password);

        // Record login log
        LoginLog log = new LoginLog();
        log.setUsername(username);
        log.setIp(request.getRemoteAddr());
        log.setUserAgent(request.getHeader("User-Agent"));

        if (user == null) {
            log.setStatus("FAIL");
            log.setMessage("用户名或密码错误");
            loginLogDao.insert(log);
            return ApiResponse.fail(401, "用户名或密码错误");
        }

        log.setStatus("SUCCESS");
        log.setMessage("登录成功");
        loginLogDao.insert(log);

        session.setAttribute("loginUser", user);

        Map<String, Object> data = new HashMap<>();
        data.put("username", user.getUsername());
        data.put("nickname", user.getNickname());
        data.put("role", user.getRole());
        data.put("avatar", user.getAvatar());
        return ApiResponse.success("登录成功", data);
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(HttpSession session) {
        session.invalidate();
        return ApiResponse.success("已退出登录");
    }

    @GetMapping("/me")
    public ApiResponse<Map<String, Object>> me(HttpSession session) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) {
            return ApiResponse.fail(401, "未登录");
        }
        Map<String, Object> data = new HashMap<>();
        data.put("username", user.getUsername());
        data.put("nickname", user.getNickname());
        data.put("role", user.getRole());
        data.put("avatar", user.getAvatar());
        return ApiResponse.success("", data);
    }

    @PutMapping("/password")
    public ApiResponse<Void> changePassword(@RequestBody Map<String, String> params, HttpSession session) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) {
            return ApiResponse.fail(401, "未登录");
        }
        String oldPwd = params.get("oldPassword");
        String newPwd = params.get("newPassword");
        if (oldPwd == null || newPwd == null) {
            return ApiResponse.fail(400, "参数不完整");
        }
        boolean ok = userService.changePassword(user.getUsername(), oldPwd, newPwd);
        if (!ok) {
            return ApiResponse.fail(400, "原密码错误");
        }
        return ApiResponse.success("密码修改成功，请重新登录");
    }
}
