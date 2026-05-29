package com.ssm.service.impl;

import com.ssm.dao.TestItemDao;
import com.ssm.dao.TestScoreDao;
import com.ssm.po.TestItem;
import com.ssm.service.DataAnalysisService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Map;

@Service
public class DataAnalysisServiceImpl implements DataAnalysisService {

    @Autowired
    private TestScoreDao testScoreDao;

    @Autowired
    private TestItemDao testItemDao;

    @Override
    public List<Map<String, Object>> findScoreDistribution(String testTerm, String className) {
        return testScoreDao.findScoreDistribution(testTerm, className);
    }

    @Override
    public List<Map<String, Object>> findItemAverages(String testTerm, String className) {
        return testScoreDao.findItemAverages(testTerm, className);
    }

    @Override
    public List<Map<String, Object>> findHistoricalTrend(String className) {
        return testScoreDao.findHistoricalTrend(className);
    }

    @Override
    public Map<String, Object> findOverallStats(String testTerm, String className) {
        return testScoreDao.findOverallStats(testTerm, className);
    }

    @Override
    public byte[] generateReportExcel(String testTerm, String className) {
        // Fetch all data
        Map<String, Object> overall = testScoreDao.findOverallStats(testTerm, className);
        List<Map<String, Object>> distribution = testScoreDao.findScoreDistribution(testTerm, className);
        List<Map<String, Object>> itemAvg = testScoreDao.findItemAverages(testTerm, className);
        List<TestItem> items = testItemDao.findAll();

        Workbook wb = new XSSFWorkbook();

        // Styles
        CellStyle headerStyle = wb.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.ROYAL_BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setFont(createFont(wb, true, (short) 14, IndexedColors.WHITE.getIndex()));
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);

        CellStyle titleStyle = wb.createCellStyle();
        titleStyle.setFont(createFont(wb, true, (short) 16, IndexedColors.DARK_BLUE.getIndex()));
        titleStyle.setAlignment(HorizontalAlignment.CENTER);

        CellStyle labelStyle = wb.createCellStyle();
        labelStyle.setFont(createFont(wb, true, (short) 11, IndexedColors.BLACK.getIndex()));
        labelStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        labelStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        CellStyle numberStyle = wb.createCellStyle();
        numberStyle.setDataFormat(wb.createDataFormat().getFormat("#,##0.00"));

        CellStyle centerStyle = wb.createCellStyle();
        centerStyle.setAlignment(HorizontalAlignment.CENTER);

        // ========== Sheet 1: 汇总统计 ==========
        Sheet summary = wb.createSheet("汇总统计");
        int r = 0;

        Row titleRow = summary.createRow(r++);
        titleRow.createCell(0).setCellValue("体测成绩分析报告");
        titleRow.getCell(0).setCellStyle(titleStyle);
        summary.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 0, 0, 4));

        r++; // blank row
        Row termRow = summary.createRow(r++);
        termRow.createCell(0).setCellValue("学期：" + testTerm + "    班级：" + className);
        termRow.getCell(0).setCellStyle(centerStyle);
        summary.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(r - 1, r - 1, 0, 4));

        r++; // blank
        // Overall stats table
        String[] statLabels = {"学生总数", "总记录数", "平均得分", "优秀人数", "良好人数", "及格人数", "不及格人数", "合格率"};
        String[] statKeys = {"total_students", "total_records", "avg_score", "excellent_count", "good_count", "pass_count", "fail_count", "pass_rate"};

        Row statHeader = summary.createRow(r++);
        statHeader.createCell(0).setCellValue("指标");
        statHeader.getCell(0).setCellStyle(headerStyle);
        statHeader.createCell(1).setCellValue("数值");
        statHeader.getCell(1).setCellStyle(headerStyle);

        for (int i = 0; i < statLabels.length; i++) {
            Row row = summary.createRow(r++);
            Cell label = row.createCell(0);
            label.setCellValue(statLabels[i]);
            label.setCellStyle(labelStyle);
            Cell val = row.createCell(1);
            Object v = overall.get(statKeys[i]);
            if (v instanceof Number) {
                if (statKeys[i].equals("pass_rate")) {
                    val.setCellValue(((Number) v).doubleValue() + "%");
                } else if (statKeys[i].equals("avg_score")) {
                    val.setCellValue(((Number) v).doubleValue());
                    val.setCellStyle(numberStyle);
                } else {
                    val.setCellValue(((Number) v).longValue());
                }
            } else {
                val.setCellValue(v != null ? v.toString() : "");
            }
        }

        r++; // blank
        // Per-item averages section
        Row itemHeader = summary.createRow(r++);
        String[] itemCols = {"项目", "平均得分", "平均测试值", "学生人数"};
        for (int i = 0; i < itemCols.length; i++) {
            Cell c = itemHeader.createCell(i);
            c.setCellValue(itemCols[i]);
            c.setCellStyle(headerStyle);
        }

        for (Map<String, Object> row : itemAvg) {
            Row dataRow = summary.createRow(r++);
            dataRow.createCell(0).setCellValue((String) row.get("item_name"));
            Cell scoreCell = dataRow.createCell(1);
            scoreCell.setCellValue(((Number) row.get("avg_score")).doubleValue());
            scoreCell.setCellStyle(numberStyle);
            Cell valCell = dataRow.createCell(2);
            Object tv = row.get("avg_test_value");
            if (tv instanceof Number) {
                valCell.setCellValue(((Number) tv).doubleValue());
                valCell.setCellStyle(numberStyle);
            } else {
                valCell.setCellValue("-");
            }
            dataRow.createCell(3).setCellValue(((Number) row.get("student_count")).longValue());
        }

        // Column widths
        summary.setColumnWidth(0, 4000);
        summary.setColumnWidth(1, 4000);
        summary.setColumnWidth(2, 4000);
        summary.setColumnWidth(3, 3000);
        summary.setColumnWidth(4, 3000);

        // ========== Sheet 2: 成绩分布 ==========
        Sheet distSheet = wb.createSheet("成绩分布");
        r = 0;

        Row distHeader = distSheet.createRow(r++);
        String[] distCols = {"等级", "人数"};
        for (int i = 0; i < distCols.length; i++) {
            Cell c = distHeader.createCell(i);
            c.setCellValue(distCols[i]);
            c.setCellStyle(headerStyle);
        }

        for (Map<String, Object> row : distribution) {
            Row dataRow = distSheet.createRow(r++);
            dataRow.createCell(0).setCellValue((String) row.get("grade_label"));
            dataRow.createCell(1).setCellValue(((Number) row.get("count")).longValue());
        }

        distSheet.setColumnWidth(0, 3000);
        distSheet.setColumnWidth(1, 3000);

        // ========== Sheet 3: 项目评分标准参考 ==========
        Sheet stdSheet = wb.createSheet("项目参考");
        r = 0;

        Row stdHeader = stdSheet.createRow(r++);
        String[] stdCols = {"项目编码", "项目名称", "单位"};
        for (int i = 0; i < stdCols.length; i++) {
            Cell c = stdHeader.createCell(i);
            c.setCellValue(stdCols[i]);
            c.setCellStyle(headerStyle);
        }

        for (TestItem item : items) {
            if (item.getStatus() == null || item.getStatus() != 1) continue;
            Row dataRow = stdSheet.createRow(r++);
            dataRow.createCell(0).setCellValue(item.getItemCode() != null ? item.getItemCode() : "");
            dataRow.createCell(1).setCellValue(item.getItemName() != null ? item.getItemName() : "");
            dataRow.createCell(2).setCellValue(item.getUnit() != null ? item.getUnit() : "");
        }

        stdSheet.setColumnWidth(0, 3000);
        stdSheet.setColumnWidth(1, 4000);
        stdSheet.setColumnWidth(2, 2000);

        // Write to bytes
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            wb.write(bos);
            return bos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("导出Excel失败", e);
        }
    }

    private Font createFont(Workbook wb, boolean bold, short size, short colorIndex) {
        Font font = wb.createFont();
        font.setFontName("微软雅黑");
        font.setBold(bold);
        font.setFontHeightInPoints(size);
        font.setColor(colorIndex);
        return font;
    }
}
