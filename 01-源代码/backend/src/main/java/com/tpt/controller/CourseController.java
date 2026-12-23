package com.tpt.controller;

import com.tpt.common.RequireRole;
import com.tpt.common.Result;
import com.tpt.service.CourseService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 课程管理接口
 */
@RestController
@RequestMapping("/api/course")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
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

    @RequireRole({"ADMIN", "TEACHER"})
    @PostMapping
    public Result<Long> create(@RequestBody Map<String, Object> body) {
        return Result.ok(courseService.save(null, body));
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        courseService.save(id, body);
        return Result.ok();
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        courseService.updateStatus(id, body.get("status"));
        return Result.ok();
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        courseService.delete(id);
        return Result.ok();
    }
}
