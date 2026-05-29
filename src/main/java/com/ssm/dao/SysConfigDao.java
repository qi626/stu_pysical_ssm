package com.ssm.dao;

import com.ssm.po.SysConfig;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SysConfigDao {
    List<SysConfig> findAll();
    SysConfig findByKey(@Param("configKey") String configKey);
    int updateByKey(@Param("configKey") String configKey, @Param("configValue") String configValue);
    int insert(SysConfig config);
}
