package com.tpt.controller;

import com.tpt.common.RequireRole;
import com.tpt.common.Result;
import com.tpt.service.HomeworkService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 作业管理接口
 */
@RestController
@RequestMapping("/api/homework")
public class HomeworkController {

    private final HomeworkService homeworkService;

    public HomeworkController(HomeworkService homeworkService) {
        this.homeworkService = homeworkService;
    }

    @RequireRole
    @GetMapping("/list")
    public Result<?> list(@RequestParam(required = false) Long courseId,
                          @RequestParam(required = false) Long classId,
                          @RequestParam(required = false) String status,
                          @RequestParam(defaultValue = "1") long page,
                          @RequestParam(defaultValue = "10") long size) {
        return Result.ok(homeworkService.page(courseId, classId, status, page, size));
    }

    @RequireRole
    @GetMapping("/{id}")
    public Result<?> detail(@PathVariable Long id) {
        return Result.ok(homeworkService.detail(id));
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @PostMapping
    public Result<Long> create(@RequestBody Map<String, Object> body) {
        return Result.ok(homeworkService.save(null, body));
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        homeworkService.save(id, body);
        return Result.ok();
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        homeworkService.delete(id);
        return Result.ok();
    }

    @RequireRole("STUDENT")
    @PostMapping("/submit")
    public Result<Void> submit(@RequestBody Map<String, Object> body) {
        homeworkService.submit(Long.valueOf(String.valueOf(body.get("homeworkId"))),
                body.get("content") == null ? null : String.valueOf(body.get("content")));
        return Result.ok();
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @PostMapping("/grade")
    public Result<Void> grade(@RequestBody Map<String, Object> body) {
        homeworkService.grade(Long.valueOf(String.valueOf(body.get("submissionId"))),
                body.get("score") == null ? null : new BigDecimal(String.valueOf(body.get("score"))),
                body.get("comment") == null ? null : String.valueOf(body.get("comment")));
        return Result.ok();
    }
}
