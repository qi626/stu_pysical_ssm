package com.ssm.dao;

import com.ssm.po.StuTestRecord;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface StuTestRecordDao {
    int insert(StuTestRecord record);
    int upsert(StuTestRecord record);
    int deleteByStuNo(@Param("stuNo") String stuNo);
    int deleteById(@Param("id") Long id);
    int update(StuTestRecord record);
    StuTestRecord findById(@Param("id") Long id);
    List<StuTestRecord> findByStuNo(@Param("stuNo") String stuNo);
    StuTestRecord findByStuNoAndTerm(@Param("stuNo") String stuNo, @Param("term") String term);
    List<StuTestRecord> findAll();
}
