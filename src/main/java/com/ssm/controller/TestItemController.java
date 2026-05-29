package com.ssm.controller;

import com.ssm.dto.ApiResponse;
import com.ssm.po.TestItem;
import com.ssm.po.TestItemStandard;
import com.ssm.po.User;
import com.ssm.service.TestItemService;
import com.ssm.util.AuthUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/test-items")
public class TestItemController {

    @Autowired
    private TestItemService testItemService;

    private User checkAdmin(HttpSession session) {
        return AuthUtil.checkRole((User) session.getAttribute("loginUser"), AuthUtil.ROLE_ADMIN);
    }

    @GetMapping
    public ApiResponse<Map<String, Object>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer status,
            HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        Map<String, Object> data = testItemService.findByPage(page, pageSize, keyword, category, status);
        return ApiResponse.success("", data);
    }

    @GetMapping("/{id}")
    public ApiResponse<TestItem> detail(@PathVariable Long id, HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        TestItem item = testItemService.findById(id);
        if (item == null) {
            return ApiResponse.fail(404, "项目不存在");
        }
        return ApiResponse.success("", item);
    }

    @PostMapping
    public ApiResponse<TestItem> create(@RequestBody TestItem item, HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        if (isBlank(item.getItemCode()) || isBlank(item.getItemName())) {
            return ApiResponse.fail(400, "项目编码和名称不能为空");
        }
        boolean ok = testItemService.save(item);
        if (!ok) {
            return ApiResponse.fail("保存失败");
        }
        return ApiResponse.success("添加成功", item);
    }

    @PutMapping("/{id}")
    public ApiResponse<TestItem> update(@PathVariable Long id, @RequestBody TestItem item, HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        item.setId(id);
        boolean ok = testItemService.updateById(item);
        if (!ok) {
            return ApiResponse.fail(404, "项目不存在");
        }
        return ApiResponse.success("更新成功", item);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id, HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        boolean ok = testItemService.deleteById(id);
        if (!ok) {
            return ApiResponse.fail(404, "项目不存在");
        }
        return ApiResponse.success("删除成功");
    }

    @PutMapping("/{id}/status")
    public ApiResponse<Void> toggleStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body,
                                          HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        Integer status = body.get("status");
        if (status == null || (status != 0 && status != 1)) {
            return ApiResponse.fail(400, "状态值无效（0 或 1）");
        }
        boolean ok = testItemService.updateStatus(id, status);
        if (!ok) {
            return ApiResponse.fail(404, "项目不存在");
        }
        return ApiResponse.success(status == 1 ? "已启用" : "已禁用");
    }

    @GetMapping("/categories")
    public ApiResponse<List<String>> categories(HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        return ApiResponse.success("", testItemService.findDistinctCategories());
    }

    // ====== Scoring standards ======

    @GetMapping("/{itemCode}/standards")
    public ApiResponse<List<TestItemStandard>> standards(@PathVariable String itemCode, HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        return ApiResponse.success("", testItemService.findStandards(itemCode));
    }

    @PostMapping("/{itemCode}/standards")
    public ApiResponse<Void> saveStandards(@PathVariable String itemCode, @RequestBody List<TestItemStandard> list,
                                           HttpSession session) {
        if (checkAdmin(session) == null) return ApiResponse.fail(403, "权限不足");
        testItemService.saveStandards(itemCode, list);
        return ApiResponse.success("保存成功");
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
