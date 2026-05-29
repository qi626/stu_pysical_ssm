package com.ssm.service;

import com.ssm.po.ClassInfo;
import com.ssm.po.Department;
import com.ssm.po.Grade;

import java.util.List;
import java.util.Map;

public interface OrganizationService {

    // ── Tree ──
    List<Map<String, Object>> getOrgTree();

    // ── Department ──
    List<Department> getAllDepartments();
    Department getDepartmentById(Integer id);
    int saveDepartment(Department department);
    int updateDepartment(Department department);
    int deleteDepartment(Integer id);

    // ── Grade ──
    List<Grade> getAllGrades();
    Grade getGradeById(Integer id);
    int saveGrade(Grade grade);
    int updateGrade(Grade grade);
    int deleteGrade(Integer id);

    // ── Class ──
    List<ClassInfo> getAllClasses();
    ClassInfo getClassById(Integer id);
    int saveClass(ClassInfo classInfo);
    int updateClass(ClassInfo classInfo);
    int updateClassOrder(Integer id, Integer classOrder);
    int deleteClass(Integer id);

    // ── Class assignment ──
    List<Map<String, Object>> getStudentsByClass(String className);
    int assignStudentsToClass(String className, List<String> stuNos);
    List<Map<String, Object>> getUnassignedStudents(String keyword);
}
