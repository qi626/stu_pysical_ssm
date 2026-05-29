package com.ssm.controller;

import com.ssm.po.LoginLog;
import com.ssm.po.User;
import com.ssm.service.UserService;
import com.ssm.dao.LoginLogDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

@Controller
@RequestMapping("/auth")
public class AuthJspController {

    @Autowired
    private UserService userService;

    @Autowired
    private LoginLogDao loginLogDao;

    @GetMapping("/login")
    public String loginPage() {
        return "page/login";
    }

    @PostMapping("/login")
    public String login(@RequestParam("username") String username,
                        @RequestParam("password") String password,
                        HttpServletRequest request, HttpSession session, Model model) {
        User user = userService.login(username, password);

        LoginLog log = new LoginLog();
        log.setUsername(username);
        log.setIp(request.getRemoteAddr());
        log.setUserAgent(request.getHeader("User-Agent"));

        if (user == null) {
            log.setStatus("FAIL");
            log.setMessage("用户名或密码错误");
            loginLogDao.insert(log);
            model.addAttribute("error", "用户名或密码错误");
            return "page/login";
        }

        log.setStatus("SUCCESS");
        log.setMessage("登录成功");
        loginLogDao.insert(log);

        session.setAttribute("loginUser", user);
        return "redirect:/";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/auth/login";
    }

    @GetMapping("/logs")
    public String logs(Model model) {
        model.addAttribute("logs", loginLogDao.findAll());
        return "page/login-logs";
    }
}
