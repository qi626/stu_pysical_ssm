package com.ssm.dao;

import com.ssm.po.TestScore;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface TestScoreDao {
    int insert(TestScore record);
    int upsert(TestScore record);
    int updateById(TestScore record);
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    int deleteById(@Param("id") Long id);
    TestScore findById(@Param("id") Long id);
    List<TestScore> findByStuNoAndTerm(@Param("stuNo") String stuNo, @Param("testTerm") String testTerm);
    List<TestScore> findByPage(@Param("offset") int offset, @Param("pageSize") int pageSize,
                               @Param("testTerm") String testTerm, @Param("className") String className,
                               @Param("stuNo") String stuNo, @Param("itemCode") String itemCode);
    long countByFilters(@Param("testTerm") String testTerm, @Param("className") String className,
                        @Param("stuNo") String stuNo, @Param("itemCode") String itemCode);
    List<Map<String, Object>> findDistinctTerms();
    int insertBatch(@Param("list") List<TestScore> list);

    // === Stats module queries ===

    List<Map<String, Object>> findStatsByPage(
            @Param("offset") int offset,
            @Param("pageSize") int pageSize,
            @Param("testTerm") String testTerm,
            @Param("className") String className,
            @Param("department") String department,
            @Param("stuNo") String stuNo,
            @Param("itemCode") String itemCode,
            @Param("gradeLabel") String gradeLabel,
            @Param("startDate") String startDate,
            @Param("endDate") String endDate);

    long countStatsByFilters(
            @Param("testTerm") String testTerm,
            @Param("className") String className,
            @Param("department") String department,
            @Param("stuNo") String stuNo,
            @Param("itemCode") String itemCode,
            @Param("gradeLabel") String gradeLabel,
            @Param("startDate") String startDate,
            @Param("endDate") String endDate);

    List<Map<String, Object>> findStudentArchive(@Param("stuNo") String stuNo);

    List<Map<String, Object>> findClassItemStats(
            @Param("testTerm") String testTerm,
            @Param("className") String className);

    List<Map<String, Object>> findRanking(
            @Param("testTerm") String testTerm,
            @Param("className") String className,
            @Param("itemCode") String itemCode);

    List<Map<String, Object>> findFailingStudents(
            @Param("testTerm") String testTerm,
            @Param("className") String className);

    // === Data analysis module queries ===

    List<Map<String, Object>> findScoreDistribution(
            @Param("testTerm") String testTerm,
            @Param("className") String className);

    List<Map<String, Object>> findItemAverages(
            @Param("testTerm") String testTerm,
            @Param("className") String className);

    List<Map<String, Object>> findHistoricalTrend(
            @Param("className") String className);

    Map<String, Object> findOverallStats(
            @Param("testTerm") String testTerm,
            @Param("className") String className);

    // === Evaluation / Warning module queries ===

    List<Map<String, Object>> findStudentWarningStatus(
            @Param("testTerm") String testTerm,
            @Param("className") String className);

    List<Map<String, Object>> findStudentTermDetail(
            @Param("stuNo") String stuNo,
            @Param("testTerm") String testTerm);
}
