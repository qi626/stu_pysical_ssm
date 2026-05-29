package com.ssm.service.impl;

import com.ssm.dao.TestItemDao;
import com.ssm.dao.TestItemStandardDao;
import com.ssm.po.TestItem;
import com.ssm.po.TestItemStandard;
import com.ssm.service.TestItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class TestItemServiceImpl implements TestItemService {

    @Autowired
    private TestItemDao testItemDao;

    @Autowired
    private TestItemStandardDao testItemStandardDao;

    @Override
    public boolean save(TestItem item) {
        return testItemDao.insert(item) > 0;
    }

    @Override
    public boolean updateById(TestItem item) {
        return testItemDao.updateById(item) > 0;
    }

    @Override
    public boolean updateStatus(Long id, Integer status) {
        return testItemDao.updateStatus(id, status) > 0;
    }

    @Override
    public boolean deleteById(Long id) {
        TestItem item = testItemDao.findById(id);
        if (item == null) return false;
        testItemStandardDao.deleteByItemCode(item.getItemCode());
        return testItemDao.deleteById(id) > 0;
    }

    @Override
    public TestItem findById(Long id) {
        return testItemDao.findById(id);
    }

    @Override
    public Map<String, Object> findByPage(int page, int pageSize, String keyword, String category, Integer status) {
        int offset = (page - 1) * pageSize;
        List<TestItem> records = testItemDao.findByPage(offset, pageSize, keyword, category, status);
        long total = testItemDao.countByFilters(keyword, category, status);
        Map<String, Object> result = new HashMap<>();
        result.put("records", records);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);
        return result;
    }

    @Override
    public List<String> findDistinctCategories() {
        return testItemDao.findDistinctCategories();
    }

    @Override
    public List<TestItemStandard> findStandards(String itemCode) {
        return testItemStandardDao.findByItemCode(itemCode);
    }

    @Override
    @Transactional
    public void saveStandards(String itemCode, List<TestItemStandard> list) {
        testItemStandardDao.deleteByItemCode(itemCode);
        if (list != null && !list.isEmpty()) {
            for (TestItemStandard s : list) {
                s.setItemCode(itemCode);
            }
            testItemStandardDao.insertBatch(list);
        }
    }
}
