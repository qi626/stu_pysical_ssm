package com.ssm.controller;

import com.ssm.dao.StuInfoDao;
import com.ssm.dto.ApiResponse;
import com.ssm.po.User;
import com.ssm.service.TestScoreService;
import com.ssm.service.TestStatsService;
import com.ssm.util.AuthUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/test-stats")
public class TestStatsController {

    @Autowired
    private TestStatsService testStatsService;

    @Autowired
    private StuInfoDao stuInfoDao;

    @Autowired
    private TestScoreService testScoreService;

    private User checkAccess(HttpSession session) {
        return AuthUtil.checkRole((User) session.getAttribute("loginUser"),
                AuthUtil.ROLE_ADMIN, AuthUtil.ROLE_TEACHER);
    }

    @GetMapping("/query")
    public ApiResponse<Map<String, Object>> query(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String term,
            @RequestParam(required = false) String className,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String stuNo,
            @RequestParam(required = false) String itemCode,
            @RequestParam(required = false) String gradeLabel,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            HttpSession session) {
        if (checkAccess(session) == null) return ApiResponse.fail(403, "权限不足");
        Map<String, Object> data = testStatsService.query(
                page, pageSize, term, className, department,
                stuNo, itemCode, gradeLabel, startDate, endDate);
        return ApiResponse.success("", data);
    }

    @GetMapping("/archive/{stuNo}")
    public ApiResponse<List<Map<String, Object>>> archive(@PathVariable String stuNo, HttpSession session) {
        if (checkAccess(session) == null) return ApiResponse.fail(403, "权限不足");
        List<Map<String, Object>> records = testStatsService.findStudentArchive(stuNo);
        return ApiResponse.success("", records);
    }

    @GetMapping("/class-stats")
    public ApiResponse<List<Map<String, Object>>> classStats(
            @RequestParam String term,
            @RequestParam String className,
            HttpSession session) {
        if (checkAccess(session) == null) return ApiResponse.fail(403, "权限不足");
        List<Map<String, Object>> stats = testStatsService.findClassItemStats(term, className);
        return ApiResponse.success("", stats);
    }

    @GetMapping("/ranking")
    public ApiResponse<List<Map<String, Object>>> ranking(
            @RequestParam String term,
            @RequestParam String className,
            @RequestParam String itemCode,
            HttpSession session) {
        if (checkAccess(session) == null) return ApiResponse.fail(403, "权限不足");
        List<Map<String, Object>> list = testStatsService.findRanking(term, className, itemCode);
        return ApiResponse.success("", list);
    }

    @GetMapping("/failing")
    public ApiResponse<List<Map<String, Object>>> failing(
            @RequestParam String term,
            @RequestParam String className,
            HttpSession session) {
        if (checkAccess(session) == null) return ApiResponse.fail(403, "权限不足");
        List<Map<String, Object>> list = testStatsService.findFailingStudents(term, className);
        return ApiResponse.success("", list);
    }

    @GetMapping("/departments")
    public ApiResponse<List<String>> departments(HttpSession session) {
        if (checkAccess(session) == null) return ApiResponse.fail(403, "权限不足");
        return ApiResponse.success("", stuInfoDao.findDistinctDepartments());
    }

    @GetMapping("/terms")
    public ApiResponse<List<String>> terms(HttpSession session) {
        if (checkAccess(session) == null) return ApiResponse.fail(403, "权限不足");
        return ApiResponse.success("", testScoreService.findDistinctTerms());
    }

    @GetMapping("/classes")
    public ApiResponse<List<String>> classes(HttpSession session) {
        if (checkAccess(session) == null) return ApiResponse.fail(403, "权限不足");
        return ApiResponse.success("", stuInfoDao.findDistinctClasses());
    }
}
