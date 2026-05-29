package com.ssm.controller;

import com.ssm.dao.OperationLogDao;
import com.ssm.dto.ApiResponse;
import com.ssm.po.OperationLog;
import com.ssm.po.TestScore;
import com.ssm.po.User;
import com.ssm.service.TestScoreService;
import com.ssm.util.AuthUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.util.*;

@RestController
@RequestMapping("/api/test-scores")
public class TestScoreController {

    @Autowired
    private TestScoreService testScoreService;

    @Autowired
    private OperationLogDao operationLogDao;

    private User checkAccess(HttpSession session) {
        return AuthUtil.checkRole((User) session.getAttribute("loginUser"),
                AuthUtil.ROLE_ADMIN, AuthUtil.ROLE_TEACHER, AuthUtil.ROLE_EDITOR);
    }

    private User checkAdmin(HttpSession session) {
        return AuthUtil.checkRole((User) session.getAttribute("loginUser"), AuthUtil.ROLE_ADMIN);
    }

    @GetMapping("/entry-data")
    public ApiResponse<Map<String, Object>> entryData(
            @RequestParam String term,
            @RequestParam String className,
            HttpSession session) {
        if (checkAccess(session) == null) return ApiResponse.fail(403, "权限不足");
        Map<String, Object> data = testScoreService.getEntryData(term, className);
        return ApiResponse.success("", data);
    }

    @PostMapping("/batch")
    public ApiResponse<Void> batchSave(@RequestBody Map<String, Object> body, HttpSession session) {
        if (checkAccess(session) == null) return ApiResponse.fail(403, "权限不足");
        String testTerm = (String) body.get("testTerm");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> scores = (List<Map<String, Object>>) body.get("scores");
        String operator = getOperatorName(session);
        if (testTerm == null || testTerm.isEmpty()) {
            return ApiResponse.fail(400, "学期不能为空");
        }
        testScoreService.batchSave(testTerm, operator, scores);
        return ApiResponse.success("保存成功");
    }

    @GetMapping("/{id}")
    public ApiResponse<TestScore> detail(@PathVariable Long id, HttpSession session) {
        if (checkAccess(session) == null) return ApiResponse.fail(403, "权限不足");
        TestScore score = testScoreService.findById(id);
        if (score == null) {
            return ApiResponse.fail(404, "成绩记录不存在");
        }
        return ApiResponse.success("", score);
    }

    @PutMapping("/{id}")
    public ApiResponse<Void> update(@PathVariable Long id, @RequestBody Map<String, Object> body, HttpSession session) {
        if (checkAccess(session) == null) return ApiResponse.fail(403, "权限不足");
        TestScore record = new TestScore();
        record.setId(id);
        Object val = body.get("testValue");
        if (val != null) {
            record.setTestValue(((Number) val).doubleValue());
        }
        Object scoreVal = body.get("score");
        if (scoreVal != null) {
            record.setScore(((Number) scoreVal).doubleValue());
        }
        record.setGradeLabel((String) body.get("gradeLabel"));
        record.setOperator(getOperatorName(session));

        boolean ok = testScoreService.updateById(record);
        if (!ok) {
            return ApiResponse.fail(404, "成绩记录不存在");
        }
        return ApiResponse.success("修改成功");
    }

    @PutMapping("/{id}/status")
    public ApiResponse<Void> toggleStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body,
                                          HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        Integer status = body.get("status");
        if (status == null || (status != 0 && status != 1)) {
            return ApiResponse.fail(400, "状态值无效（0 或 1）");
        }
        boolean ok = testScoreService.updateStatus(id, status);
        if (!ok) {
            return ApiResponse.fail(404, "成绩记录不存在");
        }
        return ApiResponse.success(status == 1 ? "已恢复" : "已作废");
    }

    @GetMapping("/history")
    public ApiResponse<Map<String, Object>> history(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String term,
            @RequestParam(required = false) String className,
            @RequestParam(required = false) String stuNo,
            @RequestParam(required = false) String itemCode,
            HttpSession session) {
        if (checkAccess(session) == null) return ApiResponse.fail(403, "权限不足");
        Map<String, Object> data = testScoreService.findByPage(page, pageSize, term, className, stuNo, itemCode);
        return ApiResponse.success("", data);
    }

    @GetMapping("/terms")
    public ApiResponse<List<String>> terms(HttpSession session) {
        if (checkAccess(session) == null) return ApiResponse.fail(403, "权限不足");
        return ApiResponse.success("", testScoreService.findDistinctTerms());
    }

    @GetMapping("/logs")
    public ApiResponse<Map<String, Object>> logs(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String targetType,
            HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        int offset = (page - 1) * pageSize;
        List<OperationLog> records = operationLogDao.findByPage(offset, pageSize, targetType);
        long total = operationLogDao.countByFilters(targetType);
        Map<String, Object> data = new HashMap<>();
        data.put("records", records);
        data.put("total", total);
        data.put("page", page);
        data.put("pageSize", pageSize);
        return ApiResponse.success("", data);
    }

    @PostMapping("/import")
    public ApiResponse<Map<String, Object>> importExcel(@RequestParam("file") MultipartFile file, HttpSession session) {
        if (checkAccess(session) == null) return ApiResponse.fail(403, "权限不足");
        if (file.isEmpty()) {
            return ApiResponse.fail(400, "请选择文件");
        }
        try {
            List<Map<String, Object>> rows = parseExcel(file);
            String operator = getOperatorName(session);
            Map<String, Object> result = testScoreService.importExcel(rows, operator);
            return ApiResponse.success("导入完成", result);
        } catch (Exception e) {
            return ApiResponse.fail("导入失败: " + e.getMessage());
        }
    }

    @GetMapping("/export")
    public void exportExcel(
            @RequestParam(required = false) String term,
            @RequestParam(required = false) String className,
            HttpServletResponse response,
            HttpSession session) {
        if (checkAccess(session) == null) {
            throw new RuntimeException("权限不足");
        }
        try {
            byte[] data = testScoreService.exportExcel(term, className);
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=test-scores.xlsx");
            response.getOutputStream().write(data);
        } catch (Exception e) {
            throw new RuntimeException("导出失败", e);
        }
    }

    private String getOperatorName(HttpSession session) {
        Object user = session.getAttribute("loginUser");
        if (user instanceof Map) {
            Object nickname = ((Map<?, ?>) user).get("nickname");
            return nickname != null ? nickname.toString() : "unknown";
        }
        return "unknown";
    }

    private List<Map<String, Object>> parseExcel(MultipartFile file) throws Exception {
        List<Map<String, Object>> rows = new ArrayList<>();
        try (org.apache.poi.ss.usermodel.Workbook wb =
                     new org.apache.poi.xssf.usermodel.XSSFWorkbook(file.getInputStream())) {
            org.apache.poi.ss.usermodel.Sheet sheet = wb.getSheetAt(0);
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                org.apache.poi.ss.usermodel.Row row = sheet.getRow(i);
                if (row == null) continue;
                String stuNo = getCellString(row.getCell(0));
                String itemCode = getCellString(row.getCell(1));
                Double testValue = getCellDouble(row.getCell(2));
                String testTerm = getCellString(row.getCell(5));
                String remark = getCellString(row.getCell(6));
                if (stuNo == null || itemCode == null) continue;
                Map<String, Object> m = new HashMap<>();
                m.put("stuNo", stuNo);
                m.put("itemCode", itemCode);
                m.put("testValue", testValue);
                m.put("testTerm", testTerm);
                m.put("remark", remark);
                rows.add(m);
            }
        }
        return rows;
    }

    private String getCellString(org.apache.poi.ss.usermodel.Cell cell) {
        if (cell == null) return null;
        switch (cell.getCellType()) {
            case STRING: return cell.getStringCellValue();
            case NUMERIC: return String.valueOf((long) cell.getNumericCellValue());
            default: return null;
        }
    }

    private Double getCellDouble(org.apache.poi.ss.usermodel.Cell cell) {
        if (cell == null) return null;
        switch (cell.getCellType()) {
            case NUMERIC: return cell.getNumericCellValue();
            case STRING:
                try { return Double.parseDouble(cell.getStringCellValue()); }
                catch (NumberFormatException e) { return null; }
            default: return null;
        }
    }
}
