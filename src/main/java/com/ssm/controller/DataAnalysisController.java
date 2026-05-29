package com.ssm.controller;

import com.ssm.dao.StuInfoDao;
import com.ssm.dao.TestItemDao;
import com.ssm.dto.ApiResponse;
import com.ssm.po.User;
import com.ssm.service.DataAnalysisService;
import com.ssm.service.TestScoreService;
import com.ssm.util.AuthUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.net.URLEncoder;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/data-analysis")
public class DataAnalysisController {

    @Autowired
    private DataAnalysisService dataAnalysisService;

    @Autowired
    private StuInfoDao stuInfoDao;

    @Autowired
    private TestScoreService testScoreService;

    @Autowired
    private TestItemDao testItemDao;

    private User checkAccess(HttpSession session) {
        return AuthUtil.checkRole((User) session.getAttribute("loginUser"),
                AuthUtil.ROLE_ADMIN, AuthUtil.ROLE_TEACHER);
    }

    @GetMapping("/distribution")
    public ApiResponse<List<Map<String, Object>>> distribution(
            @RequestParam String term, @RequestParam String className,
            HttpSession session) {
        if (checkAccess(session) == null) return ApiResponse.fail(403, "权限不足");
        return ApiResponse.success("", dataAnalysisService.findScoreDistribution(term, className));
    }

    @GetMapping("/item-averages")
    public ApiResponse<List<Map<String, Object>>> itemAverages(
            @RequestParam String term, @RequestParam String className,
            HttpSession session) {
        if (checkAccess(session) == null) return ApiResponse.fail(403, "权限不足");
        return ApiResponse.success("", dataAnalysisService.findItemAverages(term, className));
    }

    @GetMapping("/trend")
    public ApiResponse<List<Map<String, Object>>> trend(
            @RequestParam(required = false) String className,
            HttpSession session) {
        if (checkAccess(session) == null) return ApiResponse.fail(403, "权限不足");
        return ApiResponse.success("", dataAnalysisService.findHistoricalTrend(className));
    }

    @GetMapping("/overall-stats")
    public ApiResponse<Map<String, Object>> overallStats(
            @RequestParam String term, @RequestParam String className,
            HttpSession session) {
        if (checkAccess(session) == null) return ApiResponse.fail(403, "权限不足");
        return ApiResponse.success("", dataAnalysisService.findOverallStats(term, className));
    }

    @GetMapping("/report/excel")
    public void reportExcel(
            @RequestParam String term,
            @RequestParam String className,
            HttpServletResponse response,
            HttpSession session) throws Exception {
        if (checkAccess(session) == null) {
            response.sendError(403, "权限不足");
            return;
        }
        byte[] data = dataAnalysisService.generateReportExcel(term, className);
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(
                "体测分析报告_" + term + "_" + className + ".xlsx", "UTF-8"));
        response.getOutputStream().write(data);
        response.getOutputStream().flush();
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

    @GetMapping("/items")
    public ApiResponse<List<Map<String, Object>>> items(HttpSession session) {
        if (checkAccess(session) == null) return ApiResponse.fail(403, "权限不足");
        return ApiResponse.success("", testItemDao.findAll().stream()
                .filter(item -> item.getStatus() != null && item.getStatus() == 1)
                .map(item -> Map.<String, Object>of("itemCode", item.getItemCode(), "itemName", item.getItemName()))
                .collect(java.util.stream.Collectors.toList()));
    }
}
