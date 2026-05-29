package com.ssm.controller;

import com.ssm.dao.StuInfoDao;
import com.ssm.dto.ApiResponse;
import com.ssm.po.User;
import com.ssm.service.EvaluationService;
import com.ssm.service.TestScoreService;
import com.ssm.util.AuthUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/evaluation")
public class EvaluationController {

    @Autowired
    private EvaluationService evaluationService;

    @Autowired
    private TestScoreService testScoreService;

    @Autowired
    private StuInfoDao stuInfoDao;

    private User checkTeacher(HttpSession session) {
        return AuthUtil.checkRole((User) session.getAttribute("loginUser"),
                AuthUtil.ROLE_ADMIN, AuthUtil.ROLE_TEACHER);
    }

    private User checkStudent(HttpSession session) {
        return AuthUtil.checkRole((User) session.getAttribute("loginUser"),
                AuthUtil.ROLE_ADMIN, AuthUtil.ROLE_TEACHER, AuthUtil.ROLE_STUDENT);
    }

    @GetMapping("/overview")
    public ApiResponse<Map<String, Object>> overview(
            @RequestParam String term, @RequestParam String className,
            HttpSession session) {
        if (checkTeacher(session) == null) return ApiResponse.fail(403, "权限不足");
        return ApiResponse.success("", evaluationService.getWarningOverview(term, className));
    }

    @GetMapping("/failing")
    public ApiResponse<List<Map<String, Object>>> failing(
            @RequestParam String term, @RequestParam String className,
            HttpSession session) {
        if (checkTeacher(session) == null) return ApiResponse.fail(403, "权限不足");
        return ApiResponse.success("", evaluationService.getFailingStudents(term, className));
    }

    @GetMapping("/weak-items")
    public ApiResponse<List<Map<String, Object>>> weakItems(
            @RequestParam String stuNo, @RequestParam String term,
            HttpSession session) {
        if (checkStudent(session) == null) return ApiResponse.fail(403, "权限不足");
        return ApiResponse.success("", evaluationService.getStudentWeakItems(stuNo, term));
    }

    @GetMapping("/student-terms")
    public ApiResponse<List<String>> studentTerms(@RequestParam String stuNo, HttpSession session) {
        if (checkStudent(session) == null) return ApiResponse.fail(403, "权限不足");
        return ApiResponse.success("", evaluationService.getStudentTerms(stuNo));
    }

    @GetMapping("/personal-evaluation")
    public ApiResponse<Map<String, Object>> personalEvaluation(
            @RequestParam String stuNo, @RequestParam String term,
            HttpSession session) {
        if (checkStudent(session) == null) return ApiResponse.fail(403, "权限不足");
        return ApiResponse.success("", evaluationService.getPersonalEvaluation(stuNo, term));
    }

    @GetMapping("/terms")
    public ApiResponse<List<String>> terms(HttpSession session) {
        if (checkTeacher(session) == null) return ApiResponse.fail(403, "权限不足");
        return ApiResponse.success("", testScoreService.findDistinctTerms());
    }

    @GetMapping("/classes")
    public ApiResponse<List<String>> classes(HttpSession session) {
        if (checkTeacher(session) == null) return ApiResponse.fail(403, "权限不足");
        return ApiResponse.success("", stuInfoDao.findDistinctClasses());
    }
}
