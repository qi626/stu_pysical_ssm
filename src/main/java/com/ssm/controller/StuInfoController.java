package com.ssm.controller;

import com.ssm.dao.StuTestRecordDao;
import com.ssm.dto.ApiResponse;
import com.ssm.po.StuInfo;
import com.ssm.po.StuTestRecord;
import com.ssm.po.User;
import com.ssm.service.StuInfoService;
import com.ssm.util.AuthUtil;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.InputStream;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/students")
public class StuInfoController {

    @Autowired
    private StuInfoService stuInfoService;

    @Autowired
    private StuTestRecordDao stuTestRecordDao;

    private User checkRead(HttpSession session) {
        return AuthUtil.checkRole((User) session.getAttribute("loginUser"),
                AuthUtil.ROLE_ADMIN, AuthUtil.ROLE_TEACHER, AuthUtil.ROLE_EDITOR);
    }

    private User checkWrite(HttpSession session) {
        return AuthUtil.checkRole((User) session.getAttribute("loginUser"), AuthUtil.ROLE_ADMIN);
    }

    @GetMapping
    public ApiResponse<Map<String, Object>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String className,
            @RequestParam(required = false) String department,
            HttpSession session) {
        if (checkRead(session) == null) return ApiResponse.fail(403, "权限不足");
        Map<String, Object> data = stuInfoService.findByPage(page, pageSize, keyword, className, department);
        return ApiResponse.success("", data);
    }

    @GetMapping("/classes")
    public ApiResponse<List<String>> classes(HttpSession session) {
        if (checkRead(session) == null) return ApiResponse.fail(403, "权限不足");
        return ApiResponse.success("", stuInfoService.findDistinctClasses());
    }

    @GetMapping("/departments")
    public ApiResponse<List<String>> departments(HttpSession session) {
        if (checkRead(session) == null) return ApiResponse.fail(403, "权限不足");
        return ApiResponse.success("", stuInfoService.findDistinctDepartments());
    }

    @GetMapping("/{stuNo}")
    public ApiResponse<Map<String, Object>> detail(@PathVariable("stuNo") String stuNo, HttpSession session) {
        if (checkRead(session) == null) return ApiResponse.fail(403, "权限不足");
        StuInfo stuInfo = stuInfoService.findByStuNo(stuNo);
        if (stuInfo == null) {
            return ApiResponse.fail(404, "学生不存在");
        }
        List<StuTestRecord> records = stuTestRecordDao.findByStuNo(stuNo);
        Map<String, Object> data = new java.util.HashMap<>();
        data.put("student", stuInfo);
        data.put("testRecords", records);
        return ApiResponse.success("", data);
    }

    @PostMapping
    public ApiResponse<StuInfo> create(@RequestBody StuInfo stuInfo, HttpSession session) {
        if (checkWrite(session) == null) return ApiResponse.fail(403, "权限不足");
        validateStudent(stuInfo, false);
        boolean ok = stuInfoService.save(stuInfo);
        if (!ok) {
            return ApiResponse.fail("保存失败");
        }
        return ApiResponse.success("添加成功", stuInfo);
    }

    @PutMapping("/{stuNo}")
    public ApiResponse<StuInfo> update(@PathVariable("stuNo") String stuNo, @RequestBody StuInfo stuInfo,
                                       HttpSession session) {
        if (checkWrite(session) == null) return ApiResponse.fail(403, "权限不足");
        validateStudent(stuInfo, true);
        stuInfo.setStuNo(stuNo);
        boolean ok = stuInfoService.updateByStuNo(stuInfo);
        if (!ok) {
            return ApiResponse.fail(404, "学生不存在");
        }
        return ApiResponse.success("更新成功", stuInfo);
    }

    @DeleteMapping("/{stuNo}")
    public ApiResponse<Void> delete(@PathVariable("stuNo") String stuNo, HttpSession session) {
        if (checkWrite(session) == null) return ApiResponse.fail(403, "权限不足");
        boolean ok = stuInfoService.removeByStuNo(stuNo);
        if (!ok) {
            return ApiResponse.fail(404, "学生不存在");
        }
        return ApiResponse.success("删除成功");
    }

    @PostMapping("/import")
    public ApiResponse<Map<String, Object>> importExcel(@RequestParam("file") MultipartFile file, HttpSession session) {
        if (checkWrite(session) == null) return ApiResponse.fail(403, "权限不足");
        if (file.isEmpty()) {
            return ApiResponse.fail("上传文件为空");
        }
        try {
            List<StuInfo> list = parseExcel(file.getInputStream());
            int success = stuInfoService.insertBatch(list);
            Map<String, Object> result = new java.util.HashMap<>();
            result.put("total", list.size());
            result.put("success", success);
            result.put("fail", list.size() - success);
            return ApiResponse.success("导入完成", result);
        } catch (Exception e) {
            return ApiResponse.fail("导入失败: " + e.getMessage());
        }
    }

    @GetMapping("/export")
    public void exportExcel(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String className,
            @RequestParam(required = false) String department,
            HttpServletResponse response,
            HttpSession session) throws Exception {
        if (checkRead(session) == null) {
            response.sendError(403, "权限不足");
            return;
        }
        // Fetch all matching records (no pagination for export)
        Map<String, Object> pageResult = stuInfoService.findByPage(1, Integer.MAX_VALUE, keyword, className, department);
        @SuppressWarnings("unchecked")
        List<StuInfo> list = (List<StuInfo>) pageResult.get("records");

        Workbook wb = new XSSFWorkbook();
        Sheet sheet = wb.createSheet("学生信息");
        String[] headers = {"学号", "姓名", "性别", "年龄", "班级", "院系", "联系方式", "入学时间", "身高", "体重", "成绩"};
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            headerRow.createCell(i).setCellValue(headers[i]);
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        int rowIdx = 1;
        for (StuInfo s : list) {
            Row row = sheet.createRow(rowIdx++);
            row.createCell(0).setCellValue(s.getStuNo());
            row.createCell(1).setCellValue(s.getStuName());
            row.createCell(2).setCellValue(s.getGender());
            row.createCell(3).setCellValue(s.getAge() != null ? s.getAge().doubleValue() : 0);
            row.createCell(4).setCellValue(s.getClassName());
            row.createCell(5).setCellValue(s.getDepartment());
            row.createCell(6).setCellValue(s.getPhone());
            row.createCell(7).setCellValue(s.getEnrollmentDate() != null ? s.getEnrollmentDate() : "");
            row.createCell(8).setCellValue(s.getHeight() != null ? s.getHeight() : 0);
            row.createCell(9).setCellValue(s.getWeight() != null ? s.getWeight() : 0);
            row.createCell(10).setCellValue(s.getScore() != null ? s.getScore() : 0);
        }
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        String filename = URLEncoder.encode("学生信息导出.xlsx", "UTF-8");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + filename);
        wb.write(response.getOutputStream());
        wb.close();
    }

    private List<StuInfo> parseExcel(InputStream inputStream) throws Exception {
        List<StuInfo> list = new ArrayList<>();
        Workbook wb = new XSSFWorkbook(inputStream);
        Sheet sheet = wb.getSheetAt(0);
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;
            StuInfo s = new StuInfo();
            s.setStuNo(getCellString(row.getCell(0)));
            s.setStuName(getCellString(row.getCell(1)));
            s.setGender(getCellString(row.getCell(2)));
            s.setAge((int) getCellDouble(row.getCell(3)));
            s.setClassName(getCellString(row.getCell(4)));
            s.setDepartment(getCellString(row.getCell(5)));
            s.setPhone(getCellString(row.getCell(6)));
            s.setEnrollmentDate(getCellString(row.getCell(7)));
            s.setHeight(getCellDouble(row.getCell(8)));
            s.setWeight(getCellDouble(row.getCell(9)));
            s.setScore(getCellDouble(row.getCell(10)));
            if (isBlank(s.getStuNo()) || isBlank(s.getStuName())) {
                continue; // skip rows without mandatory fields
            }
            list.add(s);
        }
        wb.close();
        return list;
    }

    private String getCellString(Cell cell) {
        if (cell == null) return "";
        cell.setCellType(CellType.STRING);
        return cell.getStringCellValue().trim();
    }

    private double getCellDouble(Cell cell) {
        if (cell == null) return 0;
        try {
            if (cell.getCellType() == CellType.NUMERIC) {
                return cell.getNumericCellValue();
            }
            String val = cell.getStringCellValue().trim();
            return val.isEmpty() ? 0 : Double.parseDouble(val);
        } catch (Exception e) {
            return 0;
        }
    }

    private void validateStudent(StuInfo stuInfo, boolean update) {
        if (stuInfo == null) {
            throw new IllegalArgumentException("请求参数不能为空");
        }
        if (!update && isBlank(stuInfo.getStuNo())) {
            throw new IllegalArgumentException("学号不能为空");
        }
        if (isBlank(stuInfo.getStuName())) {
            throw new IllegalArgumentException("姓名不能为空");
        }
        if (isBlank(stuInfo.getGender())) {
            throw new IllegalArgumentException("性别不能为空");
        }
        if (stuInfo.getAge() == null || stuInfo.getAge() <= 0) {
            throw new IllegalArgumentException("年龄必须大于 0");
        }
        if (isBlank(stuInfo.getClassName())) {
            throw new IllegalArgumentException("班级不能为空");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
