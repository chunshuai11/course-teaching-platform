package com.tpt.controller;

import com.tpt.common.RequireRole;
import com.tpt.common.Result;
import com.tpt.service.ClassService;
import com.tpt.service.OpLogService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 班级和学生管理接口（教师维护，管理员/学生只读查看）
 */
@RestController
@RequestMapping("/api/class")
public class ClassController {

    private final ClassService classService;
    private final OpLogService opLogService;

    public ClassController(ClassService classService, OpLogService opLogService) {
        this.classService = classService;
        this.opLogService = opLogService;
    }

    @RequireRole("STUDENT")
    @GetMapping("/my")
    public Result<?> myClasses() {
        return Result.ok(classService.myClasses(com.tpt.common.UserContext.userId()));
    }

    @RequireRole("STUDENT")
    @GetMapping("/my/{id}")
    public Result<?> myClassDetail(@PathVariable Long id) {
        return Result.ok(classService.myClassDetail(id, com.tpt.common.UserContext.userId()));
    }

    @RequireRole({"TEACHER", "ADMIN"})
    @GetMapping("/list")
    public Result<?> groupedList() {
        return Result.ok(classService.groupedList());
    }

    @RequireRole
    @GetMapping("/all")
    public Result<?> simpleList() {
        return Result.ok(classService.simpleList());
    }

    @RequireRole({"TEACHER", "ADMIN"})
    @GetMapping("/{id}")
    public Result<?> detail(@PathVariable Long id) {
        return Result.ok(classService.detail(id));
    }

    @RequireRole("TEACHER")
    @PostMapping
    public Result<Long> create(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long id = classService.save(null, body);
        opLogService.record(request, "班级管理", "创建班级", "创建班级：" + body.get("name"));
        return Result.ok(id);
    }

    @RequireRole("TEACHER")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Map<String, Object> body, HttpServletRequest request) {
        classService.save(id, body);
        opLogService.record(request, "班级管理", "编辑班级", "编辑班级ID=" + id + "：" + body.get("name"));
        return Result.ok();
    }

    @RequireRole("TEACHER")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        classService.delete(id);
        opLogService.record(request, "班级管理", "删除班级", "删除班级ID=" + id);
        return Result.ok();
    }

    @RequireRole("TEACHER")
    @PostMapping("/{id}/addStudent")
    public Result<Void> addStudent(@PathVariable Long id, @RequestBody Map<String, String> body, HttpServletRequest request) {
        classService.addStudent(id, body.get("studentNo"));
        opLogService.record(request, "班级管理", "添加学生", "班级ID=" + id + " 添加学生 " + body.get("studentNo"));
        return Result.ok();
    }

    @RequireRole("TEACHER")
    @DeleteMapping("/{id}/student/{studentId}")
    public Result<Void> removeStudent(@PathVariable Long id, @PathVariable Long studentId, HttpServletRequest request) {
        classService.removeStudent(id, studentId);
        opLogService.record(request, "班级管理", "移除学生", "班级ID=" + id + " 移除学生ID=" + studentId);
        return Result.ok();
    }

    @RequireRole("TEACHER")
    @PostMapping("/{id}/importStudents")
    public Result<?> importStudents(@PathVariable Long id, @RequestBody Map<String, Object> body, HttpServletRequest request) {
        @SuppressWarnings("unchecked")
        List<Map<String, String>> rows = (List<Map<String, String>>) body.get("rows");
        Map<String, Object> res = classService.importStudents(id, rows);
        opLogService.record(request, "班级管理", "批量导入学生",
                "班级ID=" + id + " 导入名单，新建账号" + res.get("created") + "个，加入班级" + res.get("added") + "人");
        return Result.ok(res);
    }
}
