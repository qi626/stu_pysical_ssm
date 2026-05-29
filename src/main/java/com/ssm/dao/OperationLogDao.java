package com.ssm.dao;

import com.ssm.po.OperationLog;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface OperationLogDao {
    int insert(OperationLog log);
    List<OperationLog> findByPage(@Param("offset") int offset, @Param("pageSize") int pageSize,
                                  @Param("targetType") String targetType);
    long countByFilters(@Param("targetType") String targetType);
}
