package com.ssm.service;

import com.ssm.po.LoginLog;
import com.ssm.po.OperationLog;
import com.ssm.po.SysConfig;
import com.ssm.po.TestTerm;

import java.util.List;
import java.util.Map;

public interface SystemService {

    // ── Config ──
    List<SysConfig> getAllConfigs();
    void updateConfig(String key, String value);

    // ── Test terms ──
    List<TestTerm> getAllTerms();
    TestTerm getTermById(Integer id);
    TestTerm getCurrentTerm();
    TestTerm createTerm(TestTerm term);
    void updateTerm(TestTerm term);
    void deleteTerm(Integer id);

    // ── Login logs ──
    Map<String, Object> getLoginLogs(int page, int pageSize, String username, String status);

    // ── Operation logs ──
    Map<String, Object> getOperationLogs(int page, int pageSize, String targetType);

    // ── Backup ──
    String backupDatabase() throws Exception;
    void restoreDatabase(String sqlContent) throws Exception;
}
