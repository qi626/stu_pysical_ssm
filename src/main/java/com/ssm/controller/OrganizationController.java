package com.ssm.controller;

import com.ssm.dto.ApiResponse;
import com.ssm.po.ClassInfo;
import com.ssm.po.Department;
import com.ssm.po.Grade;
import com.ssm.po.User;
import com.ssm.service.OrganizationService;
import com.ssm.util.AuthUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/org")
public class OrganizationController {

    @Autowired
    private OrganizationService organizationService;

    private User checkAdmin(HttpSession session) {
        return AuthUtil.checkRole((User) session.getAttribute("loginUser"), AuthUtil.ROLE_ADMIN);
    }

    // ── Tree ──

    @GetMapping("/tree")
    public ApiResponse<List<Map<String, Object>>> tree(HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        return ApiResponse.success("", organizationService.getOrgTree());
    }

    // ── Department CRUD ──

    @GetMapping("/departments")
    public ApiResponse<List<Department>> listDepartments(HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        return ApiResponse.success("", organizationService.getAllDepartments());
    }

    @GetMapping("/departments/{id}")
    public ApiResponse<Department> getDepartment(@PathVariable Integer id, HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        Department dept = organizationService.getDepartmentById(id);
        if (dept == null) return ApiResponse.fail(404, "院系不存在");
        return ApiResponse.success("", dept);
    }

    @PostMapping("/departments")
    public ApiResponse<Department> createDepartment(@RequestBody Department department, HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        if (department.getName() == null || department.getName().trim().isEmpty()) {
            return ApiResponse.fail("院系名称不能为空");
        }
        organizationService.saveDepartment(department);
        return ApiResponse.success("添加成功", department);
    }

    @PutMapping("/departments/{id}")
    public ApiResponse<Department> updateDepartment(@PathVariable Integer id, @RequestBody Department department,
                                                    HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        department.setId(id);
        organizationService.updateDepartment(department);
        return ApiResponse.success("更新成功", department);
    }

    @DeleteMapping("/departments/{id}")
    public ApiResponse<Void> deleteDepartment(@PathVariable Integer id, HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        int n = organizationService.deleteDepartment(id);
        if (n == 0) return ApiResponse.fail(404, "院系不存在");
        return ApiResponse.success("删除成功");
    }

    // ── Grade CRUD ──

    @GetMapping("/grades")
    public ApiResponse<List<Grade>> listGrades(HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        return ApiResponse.success("", organizationService.getAllGrades());
    }

    @GetMapping("/grades/{id}")
    public ApiResponse<Grade> getGrade(@PathVariable Integer id, HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        Grade grade = organizationService.getGradeById(id);
        if (grade == null) return ApiResponse.fail(404, "年级不存在");
        return ApiResponse.success("", grade);
    }

    @PostMapping("/grades")
    public ApiResponse<Grade> createGrade(@RequestBody Grade grade, HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        if (grade.getName() == null || grade.getName().trim().isEmpty()) {
            return ApiResponse.fail("年级名称不能为空");
        }
        organizationService.saveGrade(grade);
        return ApiResponse.success("添加成功", grade);
    }

    @PutMapping("/grades/{id}")
    public ApiResponse<Grade> updateGrade(@PathVariable Integer id, @RequestBody Grade grade, HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        grade.setId(id);
        organizationService.updateGrade(grade);
        return ApiResponse.success("更新成功", grade);
    }

    @DeleteMapping("/grades/{id}")
    public ApiResponse<Void> deleteGrade(@PathVariable Integer id, HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        int n = organizationService.deleteGrade(id);
        if (n == 0) return ApiResponse.fail(404, "年级不存在");
        return ApiResponse.success("删除成功");
    }

    // ── Class CRUD ──

    @GetMapping("/classes")
    public ApiResponse<List<ClassInfo>> listClasses(HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        return ApiResponse.success("", organizationService.getAllClasses());
    }

    @GetMapping("/classes/{id}")
    public ApiResponse<ClassInfo> getClass(@PathVariable Integer id, HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        ClassInfo c = organizationService.getClassById(id);
        if (c == null) return ApiResponse.fail(404, "班级不存在");
        return ApiResponse.success("", c);
    }

    @PostMapping("/classes")
    public ApiResponse<ClassInfo> createClass(@RequestBody ClassInfo classInfo, HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        if (classInfo.getName() == null || classInfo.getName().trim().isEmpty()) {
            return ApiResponse.fail("班级名称不能为空");
        }
        if (classInfo.getDepartmentName() == null || classInfo.getGradeName() == null) {
            return ApiResponse.fail("请选择所属院系和年级");
        }
        organizationService.saveClass(classInfo);
        return ApiResponse.success("添加成功", classInfo);
    }

    @PutMapping("/classes/{id}")
    public ApiResponse<ClassInfo> updateClass(@PathVariable Integer id, @RequestBody ClassInfo classInfo,
                                              HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        classInfo.setId(id);
        organizationService.updateClass(classInfo);
        return ApiResponse.success("更新成功", classInfo);
    }

    @PutMapping("/classes/{id}/order")
    public ApiResponse<Void> updateClassOrder(@PathVariable Integer id, @RequestParam Integer order,
                                              HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        organizationService.updateClassOrder(id, order);
        return ApiResponse.success("排序更新成功");
    }

    @DeleteMapping("/classes/{id}")
    public ApiResponse<Void> deleteClass(@PathVariable Integer id, HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        int n = organizationService.deleteClass(id);
        if (n == 0) return ApiResponse.fail(404, "班级不存在");
        return ApiResponse.success("删除成功");
    }

    // ── Class assignment ──

    @GetMapping("/classes/{className}/students")
    public ApiResponse<List<Map<String, Object>>> getStudents(@PathVariable String className, HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        return ApiResponse.success("", organizationService.getStudentsByClass(className));
    }

    @PostMapping("/classes/{className}/assign")
    public ApiResponse<Integer> assignStudents(@PathVariable String className,
                                               @RequestBody Map<String, List<String>> body,
                                               HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        List<String> stuNos = body.get("stuNos");
        if (stuNos == null || stuNos.isEmpty()) {
            return ApiResponse.fail("请选择要分配的学生");
        }
        int count = organizationService.assignStudentsToClass(className, stuNos);
        return ApiResponse.success("成功分配 " + count + " 名学生", count);
    }

    @GetMapping("/students/unassigned")
    public ApiResponse<List<Map<String, Object>>> unassignedStudents(
            @RequestParam(required = false) String keyword, HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        return ApiResponse.success("", organizationService.getUnassignedStudents(keyword));
    }
}
