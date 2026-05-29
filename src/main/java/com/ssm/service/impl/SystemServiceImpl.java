package com.ssm.service.impl;

import com.ssm.dao.LoginLogDao;
import com.ssm.dao.OperationLogDao;
import com.ssm.dao.SysConfigDao;
import com.ssm.dao.TestTermDao;
import com.ssm.po.LoginLog;
import com.ssm.po.OperationLog;
import com.ssm.po.SysConfig;
import com.ssm.po.TestTerm;
import com.ssm.service.SystemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;

@Service
public class SystemServiceImpl implements SystemService {

    @Autowired
    private SysConfigDao sysConfigDao;

    @Autowired
    private TestTermDao testTermDao;

    @Autowired
    private LoginLogDao loginLogDao;

    @Autowired
    private OperationLogDao operationLogDao;

    // ── Config ──

    @Override
    public List<SysConfig> getAllConfigs() {
        return sysConfigDao.findAll();
    }

    @Override
    public void updateConfig(String key, String value) {
        sysConfigDao.updateByKey(key, value);
    }

    // ── Test terms ──

    @Override
    public List<TestTerm> getAllTerms() {
        return testTermDao.findAll();
    }

    @Override
    public TestTerm getTermById(Integer id) {
        return testTermDao.findById(id);
    }

    @Override
    public TestTerm getCurrentTerm() {
        return testTermDao.findCurrent();
    }

    @Override
    @Transactional
    public TestTerm createTerm(TestTerm term) {
        if (term.getIsCurrent() != null && term.getIsCurrent() == 1) {
            testTermDao.clearCurrentFlag();
        }
        if (term.getStatus() == null) term.setStatus(1);
        if (term.getIsCurrent() == null) term.setIsCurrent(0);
        testTermDao.insert(term);
        return term;
    }

    @Override
    @Transactional
    public void updateTerm(TestTerm term) {
        if (term.getIsCurrent() != null && term.getIsCurrent() == 1) {
            testTermDao.clearCurrentFlag();
        }
        testTermDao.update(term);
    }

    @Override
    @Transactional
    public void deleteTerm(Integer id) {
        testTermDao.deleteById(id);
    }

    // ── Login logs ──

    @Override
    public Map<String, Object> getLoginLogs(int page, int pageSize, String username, String status) {
        int offset = (page - 1) * pageSize;
        long total = loginLogDao.countByFilters(username, status);
        List<LoginLog> records = loginLogDao.findByPage(offset, pageSize, username, status);
        Map<String, Object> result = new HashMap<>();
        result.put("records", records);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);
        return result;
    }

    // ── Operation logs ──

    @Override
    public Map<String, Object> getOperationLogs(int page, int pageSize, String targetType) {
        int offset = (page - 1) * pageSize;
        long total = operationLogDao.countByFilters(targetType);
        List<OperationLog> records = operationLogDao.findByPage(offset, pageSize, targetType);
        Map<String, Object> result = new HashMap<>();
        result.put("records", records);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);
        return result;
    }

    // ── Backup / Restore ──

    @Override
    public String backupDatabase() throws Exception {
        String dbName = "student";
        String dbUser = "root";
        String dbPass = "qizhiqiang0626";
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String fileName = "backup_" + dbName + "_" + timestamp + ".sql";

        // Build mysqldump command
        ProcessBuilder pb = new ProcessBuilder(
                "mysqldump", "-u" + dbUser, "-p" + dbPass,
                "--add-drop-database", "--databases", dbName,
                "--default-character-set=utf8mb4"
        );
        pb.redirectErrorStream(true);
        Process process = pb.start();

        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
        }
        int exitCode = process.waitFor();
        if (exitCode != 0) {
            throw new RuntimeException("数据库备份失败，mysqldump 退出码: " + exitCode);
        }
        return sb.toString();
    }

    @Override
    public void restoreDatabase(String sqlContent) throws Exception {
        String dbUser = "root";
        String dbPass = "qizhiqiang0626";
        String dbName = "student";

        ProcessBuilder pb = new ProcessBuilder(
                "mysql", "-u" + dbUser, "-p" + dbPass, dbName,
                "--default-character-set=utf8mb4"
        );
        Process process = pb.start();

        try (OutputStream os = process.getOutputStream()) {
            os.write(sqlContent.getBytes(StandardCharsets.UTF_8));
            os.flush();
        }

        StringBuilder error = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getErrorStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                error.append(line).append("\n");
            }
        }

        int exitCode = process.waitFor();
        if (exitCode != 0) {
            throw new RuntimeException("数据库恢复失败: " + error.toString());
        }
    }
}
