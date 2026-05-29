package com.ssm.service.impl;

import com.ssm.dao.OperationLogDao;
import com.ssm.dao.StuInfoDao;
import com.ssm.dao.TestItemDao;
import com.ssm.dao.TestItemStandardDao;
import com.ssm.dao.TestScoreDao;
import com.ssm.po.OperationLog;
import com.ssm.po.StuInfo;
import com.ssm.po.TestItem;
import com.ssm.po.TestItemStandard;
import com.ssm.po.TestScore;
import com.ssm.service.TestScoreService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TestScoreServiceImpl implements TestScoreService {

    @Autowired
    private TestScoreDao testScoreDao;

    @Autowired
    private StuInfoDao stuInfoDao;

    @Autowired
    private TestItemDao testItemDao;

    @Autowired
    private TestItemStandardDao testItemStandardDao;

    @Autowired
    private OperationLogDao operationLogDao;

    @Override
    public Map<String, Object> getEntryData(String testTerm, String className) {
        Map<String, Object> result = new HashMap<>();

        // 1. Students in the class
        List<StuInfo> students = stuInfoDao.findByClassName(className);
        List<Map<String, Object>> studentList = new ArrayList<>();
        for (StuInfo s : students) {
            Map<String, Object> m = new HashMap<>();
            m.put("stuNo", s.getStuNo());
            m.put("stuName", s.getStuName());
            m.put("gender", s.getGender());
            m.put("className", s.getClassName());
            studentList.add(m);
        }
        result.put("students", studentList);

        // 2. Active test items
        List<TestItem> allItems = testItemDao.findAll().stream()
                .filter(item -> item.getStatus() != null && item.getStatus() == 1)
                .collect(Collectors.toList());
        result.put("items", allItems);

        // 3. Existing scores keyed by "stuNo_itemCode"
        Map<String, Map<String, Object>> scoreMap = new HashMap<>();
        if (testTerm != null && !testTerm.isEmpty()) {
            for (StuInfo stu : students) {
                List<TestScore> scores = testScoreDao.findByStuNoAndTerm(stu.getStuNo(), testTerm);
                for (TestScore s : scores) {
                    Map<String, Object> m = new HashMap<>();
                    m.put("id", s.getId());
                    m.put("testValue", s.getTestValue());
                    m.put("score", s.getScore());
                    m.put("gradeLabel", s.getGradeLabel());
                    m.put("status", s.getStatus());
                    m.put("remark", s.getRemark());
                    scoreMap.put(stu.getStuNo() + "_" + s.getItemCode(), m);
                }
            }
        }
        result.put("scores", scoreMap);

        // 4. Scoring standards keyed by itemCode
        Map<String, List<Map<String, Object>>> standardsMap = new HashMap<>();
        for (TestItem item : allItems) {
            List<TestItemStandard> stds = testItemStandardDao.findByItemCode(item.getItemCode());
            List<Map<String, Object>> list = new ArrayList<>();
            for (TestItemStandard s : stds) {
                Map<String, Object> m = new HashMap<>();
                m.put("gender", s.getGender());
                m.put("minValue", s.getMinValue());
                m.put("maxValue", s.getMaxValue());
                m.put("score", s.getScore());
                m.put("gradeLabel", s.getGradeLabel());
                list.add(m);
            }
            standardsMap.put(item.getItemCode(), list);
        }
        result.put("standards", standardsMap);

        return result;
    }

    @Override
    @Transactional
    public boolean batchSave(String testTerm, String operator, List<Map<String, Object>> scores) {
        if (scores == null || scores.isEmpty()) return true;

        int count = 0;

        for (Map<String, Object> row : scores) {
            String stuNo = (String) row.get("stuNo");
            String itemCode = (String) row.get("itemCode");
            String remark = (String) row.get("remark");

            Double testValue = parseDouble(row.get("testValue"));

            // Calculate score from standards
            String gender = getStudentGender(stuNo);
            Double scoreVal = 0.0;
            String grade = "";
            if (testValue != null && gender != null) {
                List<TestItemStandard> standards = testItemStandardDao.findByItemCode(itemCode);
                for (TestItemStandard s : standards) {
                    if (!s.getGender().equals(gender)) continue;
                    if (s.getMinValue() != null && s.getMaxValue() != null
                            && testValue >= s.getMinValue() && testValue < s.getMaxValue()) {
                        scoreVal = s.getScore();
                        grade = s.getGradeLabel();
                        break;
                    }
                }
            }

            TestScore record = new TestScore();
            record.setStuNo(stuNo);
            record.setItemCode(itemCode);
            record.setTestValue(testValue);
            record.setScore(scoreVal);
            record.setGradeLabel(grade);
            record.setTestTerm(testTerm);
            record.setOperator(operator);
            record.setRemark(remark != null ? remark : "");

            testScoreDao.upsert(record);
            count++;
        }

        // Operation log
        OperationLog log = new OperationLog();
        log.setOperator(operator);
        log.setActionType("INSERT");
        log.setTargetType("TEST_SCORE");
        log.setTargetId("batch:" + count + "条");
        log.setDetail("学期=" + testTerm);
        operationLogDao.insert(log);

        return true;
    }

    @Override
    public boolean updateById(TestScore record) {
        int rows = testScoreDao.updateById(record);
        if (rows > 0) {
            OperationLog log = new OperationLog();
            log.setOperator(record.getOperator());
            log.setActionType("UPDATE");
            log.setTargetType("TEST_SCORE");
            log.setTargetId(String.valueOf(record.getId()));
            log.setDetail("testValue=" + record.getTestValue() + ", score=" + record.getScore());
            operationLogDao.insert(log);
        }
        return rows > 0;
    }

    @Override
    public boolean updateStatus(Long id, Integer status) {
        TestScore existing = testScoreDao.findById(id);
        if (existing == null) return false;
        int rows = testScoreDao.updateStatus(id, status);
        if (rows > 0) {
            OperationLog log = new OperationLog();
            log.setActionType(status == 0 ? "DISABLE" : "ENABLE");
            log.setTargetType("TEST_SCORE");
            log.setTargetId(String.valueOf(id));
            log.setDetail("状态=" + (status == 0 ? "作废" : "恢复") +
                    ", 学号=" + existing.getStuNo() + ", 项目=" + existing.getItemCode());
            operationLogDao.insert(log);
        }
        return rows > 0;
    }

    @Override
    public TestScore findById(Long id) {
        return testScoreDao.findById(id);
    }

    @Override
    public Map<String, Object> findByPage(int page, int pageSize, String testTerm, String className,
                                           String stuNo, String itemCode) {
        int offset = (page - 1) * pageSize;
        List<TestScore> records = testScoreDao.findByPage(offset, pageSize, testTerm, className, stuNo, itemCode);
        long total = testScoreDao.countByFilters(testTerm, className, stuNo, itemCode);
        Map<String, Object> result = new HashMap<>();
        result.put("records", records);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);
        return result;
    }

    @Override
    public List<String> findDistinctTerms() {
        List<Map<String, Object>> list = testScoreDao.findDistinctTerms();
        return list.stream().map(m -> (String) m.get("test_term")).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public Map<String, Object> importExcel(List<Map<String, Object>> rows, String operator) {
        int success = 0;
        int fail = 0;

        for (Map<String, Object> row : rows) {
            try {
                String stuNo = (String) row.get("stuNo");
                String itemCode = (String) row.get("itemCode");
                String testTerm = (String) row.get("testTerm");
                String remark = (String) row.get("remark");
                Double testValue = parseDouble(row.get("testValue"));
                if (stuNo == null || itemCode == null || testTerm == null) {
                    fail++;
                    continue;
                }

                String gender = getStudentGender(stuNo);
                Double scoreVal = 0.0;
                String grade = "";
                if (testValue != null && gender != null) {
                    List<TestItemStandard> standards = testItemStandardDao.findByItemCode(itemCode);
                    for (TestItemStandard s : standards) {
                        if (!s.getGender().equals(gender)) continue;
                        if (s.getMinValue() != null && s.getMaxValue() != null
                                && testValue >= s.getMinValue() && testValue < s.getMaxValue()) {
                            scoreVal = s.getScore();
                            grade = s.getGradeLabel();
                            break;
                        }
                    }
                }

                TestScore record = new TestScore();
                record.setStuNo(stuNo);
                record.setItemCode(itemCode);
                record.setTestValue(testValue);
                record.setScore(scoreVal);
                record.setGradeLabel(grade);
                record.setTestTerm(testTerm);
                record.setOperator(operator);
                record.setRemark(remark != null ? remark : "");
                testScoreDao.upsert(record);
                success++;
            } catch (Exception e) {
                fail++;
            }
        }

        OperationLog log = new OperationLog();
        log.setOperator(operator);
        log.setActionType("IMPORT");
        log.setTargetType("TEST_SCORE");
        log.setTargetId("import:" + success + "成功/" + fail + "失败");
        log.setDetail("导入完成");
        operationLogDao.insert(log);

        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        result.put("fail", fail);
        return result;
    }

    @Override
    public byte[] exportExcel(String testTerm, String className) {
        List<TestScore> records = testScoreDao.findByPage(0, 100000, testTerm, className, null, null);

        Workbook wb = new XSSFWorkbook();
        Sheet sheet = wb.createSheet("体测成绩");
        Row header = sheet.createRow(0);
        String[] cols = {"学号", "项目编码", "测试值", "得分", "等级", "学期", "备注"};
        for (int i = 0; i < cols.length; i++) {
            header.createCell(i).setCellValue(cols[i]);
        }

        int rowIdx = 1;
        for (TestScore s : records) {
            Row r = sheet.createRow(rowIdx++);
            r.createCell(0).setCellValue(s.getStuNo() != null ? s.getStuNo() : "");
            r.createCell(1).setCellValue(s.getItemCode() != null ? s.getItemCode() : "");
            r.createCell(2).setCellValue(s.getTestValue() != null ? s.getTestValue() : 0);
            r.createCell(3).setCellValue(s.getScore() != null ? s.getScore() : 0);
            r.createCell(4).setCellValue(s.getGradeLabel() != null ? s.getGradeLabel() : "");
            r.createCell(5).setCellValue(s.getTestTerm() != null ? s.getTestTerm() : "");
            r.createCell(6).setCellValue(s.getRemark() != null ? s.getRemark() : "");
        }

        try (ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            wb.write(bos);
            return bos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("导出Excel失败", e);
        }
    }

    private String getStudentGender(String stuNo) {
        StuInfo stu = stuInfoDao.findByStuNo(stuNo);
        return stu != null ? stu.getGender() : null;
    }

    private Double parseDouble(Object obj) {
        if (obj == null) return null;
        if (obj instanceof Number) return ((Number) obj).doubleValue();
        try {
            return Double.parseDouble(obj.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
