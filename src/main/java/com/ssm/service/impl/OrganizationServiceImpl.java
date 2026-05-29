package com.ssm.service.impl;

import com.ssm.dao.ClassInfoDao;
import com.ssm.dao.DepartmentDao;
import com.ssm.dao.GradeDao;
import com.ssm.dao.StuInfoDao;
import com.ssm.po.ClassInfo;
import com.ssm.po.Department;
import com.ssm.po.Grade;
import com.ssm.po.StuInfo;
import com.ssm.service.OrganizationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrganizationServiceImpl implements OrganizationService {

    @Autowired
    private DepartmentDao departmentDao;

    @Autowired
    private GradeDao gradeDao;

    @Autowired
    private ClassInfoDao classInfoDao;

    @Autowired
    private StuInfoDao stuInfoDao;

    // ── Tree ──

    @Override
    public List<Map<String, Object>> getOrgTree() {
        List<Department> departments = departmentDao.findAll("sort_order");
        List<Grade> grades = gradeDao.findAll("sort_order");
        List<ClassInfo> classes = classInfoDao.findAllWithStudentCount();

        // Build tree: department > grade > class
        List<Map<String, Object>> tree = new ArrayList<>();

        for (Department dept : departments) {
            Map<String, Object> deptNode = new LinkedHashMap<>();
            deptNode.put("id", "dept-" + dept.getId());
            deptNode.put("label", dept.getName());
            deptNode.put("type", "department");
            deptNode.put("raw", dept);
            deptNode.put("children", new ArrayList<>());

            // Group classes by grade within this department
            Map<String, List<ClassInfo>> gradeGroups = classes.stream()
                    .filter(c -> dept.getName().equals(c.getDepartmentName()))
                    .collect(Collectors.groupingBy(ClassInfo::getGradeName, LinkedHashMap::new, Collectors.toList()));

            List<Map<String, Object>> gradeChildren = new ArrayList<>();

            for (Grade g : grades) {
                List<ClassInfo> deptGradeClasses = gradeGroups.get(g.getName());
                if (deptGradeClasses == null || deptGradeClasses.isEmpty()) continue;

                Map<String, Object> gradeNode = new LinkedHashMap<>();
                gradeNode.put("id", "grade-" + g.getId());
                gradeNode.put("label", g.getName());
                gradeNode.put("type", "grade");
                gradeNode.put("raw", g);

                List<Map<String, Object>> classChildren = new ArrayList<>();
                for (ClassInfo c : deptGradeClasses) {
                    Map<String, Object> classNode = new LinkedHashMap<>();
                    classNode.put("id", "class-" + c.getId());
                    classNode.put("label", c.getName() + "（" + (c.getStudentCount() != null ? c.getStudentCount() : 0) + "人）");
                    classNode.put("type", "class");
                    classNode.put("raw", c);
                    classChildren.add(classNode);
                }
                gradeNode.put("children", classChildren);
                gradeChildren.add(gradeNode);
            }

            deptNode.put("children", gradeChildren);
            tree.add(deptNode);
        }

        return tree;
    }

    // ── Department ──

    @Override
    public List<Department> getAllDepartments() {
        return departmentDao.findAll("sort_order");
    }

    @Override
    public Department getDepartmentById(Integer id) {
        return departmentDao.findById(id);
    }

    @Override
    public int saveDepartment(Department department) {
        if (department.getSortOrder() == null) department.setSortOrder(0);
        return departmentDao.insert(department);
    }

    @Override
    public int updateDepartment(Department department) {
        return departmentDao.update(department);
    }

    @Override
    @Transactional
    public int deleteDepartment(Integer id) {
        Department dept = departmentDao.findById(id);
        if (dept == null) return 0;
        // Also delete related classes
        List<ClassInfo> classes = classInfoDao.findByDepartment(dept.getName());
        for (ClassInfo c : classes) {
            classInfoDao.deleteById(c.getId());
        }
        return departmentDao.deleteById(id);
    }

    // ── Grade ──

    @Override
    public List<Grade> getAllGrades() {
        return gradeDao.findAll("sort_order");
    }

    @Override
    public Grade getGradeById(Integer id) {
        return gradeDao.findById(id);
    }

    @Override
    public int saveGrade(Grade grade) {
        if (grade.getSortOrder() == null) grade.setSortOrder(0);
        return gradeDao.insert(grade);
    }

    @Override
    public int updateGrade(Grade grade) {
        return gradeDao.update(grade);
    }

    @Override
    @Transactional
    public int deleteGrade(Integer id) {
        Grade grade = gradeDao.findById(id);
        if (grade == null) return 0;
        // Also delete related classes
        List<ClassInfo> classes = classInfoDao.findByGrade(grade.getName());
        for (ClassInfo c : classes) {
            classInfoDao.deleteById(c.getId());
        }
        return gradeDao.deleteById(id);
    }

    // ── Class ──

    @Override
    public List<ClassInfo> getAllClasses() {
        return classInfoDao.findAll("class_order");
    }

    @Override
    public ClassInfo getClassById(Integer id) {
        return classInfoDao.findById(id);
    }

    @Override
    public int saveClass(ClassInfo classInfo) {
        if (classInfo.getClassOrder() == null) classInfo.setClassOrder(0);
        return classInfoDao.insert(classInfo);
    }

    @Override
    public int updateClass(ClassInfo classInfo) {
        return classInfoDao.update(classInfo);
    }

    @Override
    public int updateClassOrder(Integer id, Integer classOrder) {
        return classInfoDao.updateOrder(id, classOrder);
    }

    @Override
    public int deleteClass(Integer id) {
        return classInfoDao.deleteById(id);
    }

    // ── Class assignment ──

    @Override
    public List<Map<String, Object>> getStudentsByClass(String className) {
        List<StuInfo> students = stuInfoDao.findByClassName(className);
        List<Map<String, Object>> result = new ArrayList<>();
        for (StuInfo s : students) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("stuNo", s.getStuNo());
            item.put("stuName", s.getStuName());
            item.put("gender", s.getGender());
            result.add(item);
        }
        return result;
    }

    @Override
    @Transactional
    public int assignStudentsToClass(String className, List<String> stuNos) {
        int count = 0;
        for (String stuNo : stuNos) {
            StuInfo stu = stuInfoDao.findByStuNo(stuNo);
            if (stu != null) {
                stu.setClassName(className);
                stuInfoDao.updateByStuNo(stu);
                count++;
            }
        }
        return count;
    }

    @Override
    public List<Map<String, Object>> getUnassignedStudents(String keyword) {
        // Students whose className is empty or null
        List<StuInfo> all = stuInfoDao.findAll();
        List<Map<String, Object>> result = new ArrayList<>();
        for (StuInfo s : all) {
            if (s.getClassName() == null || s.getClassName().trim().isEmpty()) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("stuNo", s.getStuNo());
                item.put("stuName", s.getStuName());
                result.add(item);
            }
        }
        // Filter by keyword
        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = keyword.trim().toLowerCase();
            result = result.stream()
                    .filter(m -> m.get("stuNo").toString().toLowerCase().contains(kw)
                            || m.get("stuName").toString().toLowerCase().contains(kw))
                    .collect(Collectors.toList());
        }
        return result;
    }
}
