package com.ssm.controller;

import com.ssm.po.StuInfo;
import com.ssm.service.StuInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/stu")
public class StuInfoJspController {

    @Autowired
    private StuInfoService stuInfoService;

    @GetMapping("/insert")
    public String insertPage() {
        return "page/insert-stu";
    }

    @PostMapping("/insert")
    public String insert(StuInfo stuInfo, Model model) {
        boolean ok = stuInfoService.save(stuInfo);
        model.addAttribute("ok", ok);
        model.addAttribute("message", ok ? "添加成功" : "添加失败");
        return "page/insert-stu-tijiao";
    }

    @GetMapping("/delete")
    public String deletePage() {
        return "page/delete-stu";
    }

    @PostMapping("/delete")
    public String delete(@RequestParam("stuNo") String stuNo, Model model) {
        boolean ok = stuInfoService.removeByStuNo(stuNo);
        model.addAttribute("ok", ok);
        model.addAttribute("message", ok ? "删除成功" : "删除失败，学号不存在");
        return "page/delete-stu-tijiao";
    }

    @GetMapping("/find")
    public String findPage(Model model) {
        List<StuInfo> list = stuInfoService.findAll();
        model.addAttribute("students", list);
        return "page/find-stu";
    }

    @PostMapping("/find")
    public String find(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
        List<StuInfo> list = stuInfoService.findAll();
        model.addAttribute("students", list);
        model.addAttribute("keyword", keyword);
        return "page/find-stu";
    }

    @GetMapping("/update")
    public String updatePage() {
        return "page/update-stu";
    }

    @PostMapping("/update")
    public String update(StuInfo stuInfo, Model model) {
        boolean ok = stuInfoService.updateByStuNo(stuInfo);
        model.addAttribute("ok", ok);
        model.addAttribute("message", ok ? "更新成功" : "更新失败，学号不存在");
        return "page/update-stu-tijiao";
    }
}
