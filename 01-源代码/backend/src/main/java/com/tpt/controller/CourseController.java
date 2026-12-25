package com.tpt.controller;

import com.tpt.common.RequireRole;
import com.tpt.common.Result;
import com.tpt.service.CourseService;
import com.tpt.service.OpLogService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 课程管理接口（教师维护，管理员/学生只读查看）
 */
@RestController
@RequestMapping("/api/course")
public class CourseController {

    private final CourseService courseService;
    private final OpLogService opLogService;

    public CourseController(CourseService courseService, OpLogService opLogService) {
        this.courseService = courseService;
        this.opLogService = opLogService;
    }

    @RequireRole
    @GetMapping("/list")
    public Result<?> list(@RequestParam(required = false) String keyword,
                          @RequestParam(required = false) String status) {
        return Result.ok(courseService.list(keyword, status));
    }

    @RequireRole
    @GetMapping("/all")
    public Result<?> simpleList() {
        return Result.ok(courseService.simpleList());
    }

    @RequireRole
    @GetMapping("/{id}")
    public Result<?> detail(@PathVariable Long id) {
        return Result.ok(courseService.detail(id));
    }

    @RequireRole("TEACHER")
    @PostMapping
    public Result<Long> create(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long id = courseService.save(null, body);
        opLogService.record(request, "课程管理", "创建课程", "创建课程：" + body.get("name"));
        return Result.ok(id);
    }

    @RequireRole("TEACHER")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Map<String, Object> body, HttpServletRequest request) {
        courseService.save(id, body);
        opLogService.record(request, "课程管理", "编辑课程", "编辑课程ID=" + id + "：" + body.get("name"));
        return Result.ok();
    }

    @RequireRole("TEACHER")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body, HttpServletRequest request) {
        courseService.updateStatus(id, body.get("status"));
        opLogService.record(request, "课程管理", "状态变更",
                "课程ID=" + id + " 状态变更为 " + ("CLOSED".equals(body.get("status")) ? "结课" : "开课"));
        return Result.ok();
    }

    @RequireRole("TEACHER")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        courseService.delete(id);
        opLogService.record(request, "课程管理", "删除课程", "删除课程ID=" + id);
        return Result.ok();
    }
}
