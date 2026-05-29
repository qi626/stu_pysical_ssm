package com.ssm.service.impl;

import com.ssm.dao.StuInfoDao;
import com.ssm.po.StuInfo;
import com.ssm.service.StuInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StuInfoServiceImpl implements StuInfoService {

    @Autowired
    private StuInfoDao stuInfoDao;

    @Override
    public boolean save(StuInfo stuInfo) {
        return stuInfoDao.insert(stuInfo) > 0;
    }

    @Override
    public boolean removeByStuNo(String stuNo) {
        return stuInfoDao.deleteByStuNo(stuNo) > 0;
    }

    @Override
    public boolean updateByStuNo(StuInfo stuInfo) {
        return stuInfoDao.updateByStuNo(stuInfo) > 0;
    }

    @Override
    public StuInfo findByStuNo(String stuNo) {
        return stuInfoDao.findByStuNo(stuNo);
    }

    @Override
    public List<StuInfo> findAll() {
        return stuInfoDao.findAll();
    }

    @Override
    public Map<String, Object> findByPage(int page, int pageSize, String keyword, String className, String department) {
        int offset = (page - 1) * pageSize;
        List<StuInfo> records = stuInfoDao.findByPage(offset, pageSize, keyword, className, department);
        long total = stuInfoDao.countByFilters(keyword, className, department);
        Map<String, Object> result = new HashMap<>();
        result.put("records", records);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);
        return result;
    }

    @Override
    public int insertBatch(List<StuInfo> list) {
        if (list == null || list.isEmpty()) return 0;
        return stuInfoDao.insertBatch(list);
    }

    @Override
    public List<String> findDistinctClasses() {
        return stuInfoDao.findDistinctClasses();
    }

    @Override
    public List<String> findDistinctDepartments() {
        return stuInfoDao.findDistinctDepartments();
    }
}
