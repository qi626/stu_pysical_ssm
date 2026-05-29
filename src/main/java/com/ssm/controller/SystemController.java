package com.ssm.controller;

import com.ssm.dto.ApiResponse;
import com.ssm.po.LoginLog;
import com.ssm.po.OperationLog;
import com.ssm.po.SysConfig;
import com.ssm.po.TestTerm;
import com.ssm.po.User;
import com.ssm.service.SystemService;
import com.ssm.util.AuthUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/system")
public class SystemController {

    @Autowired
    private SystemService systemService;

    private User checkAdmin(HttpSession session) {
        return AuthUtil.checkRole((User) session.getAttribute("loginUser"), AuthUtil.ROLE_ADMIN);
    }

    // ── Config ──

    @GetMapping("/configs")
    public ApiResponse<List<SysConfig>> getConfigs(HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        return ApiResponse.success("", systemService.getAllConfigs());
    }

    @PutMapping("/configs/{key}")
    public ApiResponse<Void> updateConfig(@PathVariable String key, @RequestBody Map<String, String> body,
                                          HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        String value = body.get("value");
        if (value == null) value = "";
        systemService.updateConfig(key, value);
        return ApiResponse.success("保存成功");
    }

    // ── Test terms ──

    @GetMapping("/terms")
    public ApiResponse<List<TestTerm>> getTerms(HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        return ApiResponse.success("", systemService.getAllTerms());
    }

    @GetMapping("/terms/current")
    public ApiResponse<TestTerm> getCurrentTerm(HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        return ApiResponse.success("", systemService.getCurrentTerm());
    }

    @GetMapping("/terms/{id}")
    public ApiResponse<TestTerm> getTerm(@PathVariable Integer id, HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        TestTerm term = systemService.getTermById(id);
        if (term == null) return ApiResponse.fail(404, "学期不存在");
        return ApiResponse.success("", term);
    }

    @PostMapping("/terms")
    public ApiResponse<TestTerm> createTerm(@RequestBody TestTerm term, HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        if (term.getTermName() == null || term.getTermName().trim().isEmpty()) {
            return ApiResponse.fail("学期名称不能为空");
        }
        if (term.getAcademicYear() == null || term.getAcademicYear().trim().isEmpty()) {
            return ApiResponse.fail("学年不能为空");
        }
        if (term.getSemester() == null || (term.getSemester() != 1 && term.getSemester() != 2)) {
            return ApiResponse.fail("请选择学期（第一学期/第二学期）");
        }
        systemService.createTerm(term);
        return ApiResponse.success("添加成功", term);
    }

    @PutMapping("/terms/{id}")
    public ApiResponse<TestTerm> updateTerm(@PathVariable Integer id, @RequestBody TestTerm term,
                                            HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        term.setId(id);
        systemService.updateTerm(term);
        return ApiResponse.success("更新成功", term);
    }

    @DeleteMapping("/terms/{id}")
    public ApiResponse<Void> deleteTerm(@PathVariable Integer id, HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        systemService.deleteTerm(id);
        return ApiResponse.success("删除成功");
    }

    // ── Login logs ──

    @GetMapping("/login-logs")
    public ApiResponse<Map<String, Object>> getLoginLogs(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String status,
            HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        return ApiResponse.success("", systemService.getLoginLogs(page, pageSize, username, status));
    }

    // ── Operation logs ──

    @GetMapping("/operation-logs")
    public ApiResponse<Map<String, Object>> getOperationLogs(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String targetType,
            HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        return ApiResponse.success("", systemService.getOperationLogs(page, pageSize, targetType));
    }

    // ── Backup / Restore ──

    @GetMapping("/backup")
    public void backup(HttpServletResponse response, HttpSession session) throws Exception {
        if (checkAdmin(session) == null) {
            response.sendError(403, "权限不足");
            return;
        }
        String sql = systemService.backupDatabase();
        String fileName = "backup_student_" +
                new java.text.SimpleDateFormat("yyyyMMdd_HHmmss").format(new java.util.Date()) + ".sql";
        response.setContentType("application/octet-stream;charset=UTF-8");
        response.setHeader("Content-Disposition",
                "attachment; filename=\"" + URLEncoder.encode(fileName, StandardCharsets.UTF_8.name()) + "\"");
        response.getOutputStream().write(sql.getBytes(StandardCharsets.UTF_8));
        response.getOutputStream().flush();
    }

    @PostMapping("/restore")
    public ApiResponse<Void> restore(@RequestBody Map<String, String> body, HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        String sql = body.get("sql");
        if (sql == null || sql.trim().isEmpty()) {
            return ApiResponse.fail("请提供备份文件内容");
        }
        try {
            systemService.restoreDatabase(sql);
            return ApiResponse.success("数据恢复成功，请重新登录");
        } catch (Exception e) {
            return ApiResponse.fail("恢复失败: " + e.getMessage());
        }
    }
}
