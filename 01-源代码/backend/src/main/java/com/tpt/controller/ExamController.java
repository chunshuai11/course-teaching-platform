package com.tpt.controller;

import com.tpt.common.RequireRole;
import com.tpt.common.Result;
import com.tpt.service.ExamService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 考试管理接口
 */
@RestController
@RequestMapping("/api/exam")
public class ExamController {

    private final ExamService examService;

    public ExamController(ExamService examService) {
        this.examService = examService;
    }

    @RequireRole
    @GetMapping("/list")
    public Result<?> list(@RequestParam(required = false) Long courseId,
                          @RequestParam(required = false) String status,
                          @RequestParam(defaultValue = "1") long page,
                          @RequestParam(defaultValue = "10") long size) {
        return Result.ok(examService.page(courseId, status, page, size));
    }

    @RequireRole
    @GetMapping("/{id}")
    public Result<?> detail(@PathVariable Long id) {
        return Result.ok(examService.detail(id));
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @PostMapping
    public Result<Long> create(@RequestBody Map<String, Object> body) {
        return Result.ok(examService.save(null, body));
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        examService.save(id, body);
        return Result.ok();
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        examService.delete(id);
        return Result.ok();
    }

    @RequireRole("STUDENT")
    @PostMapping("/{id}/start")
    public Result<?> start(@PathVariable Long id) {
        return Result.ok(examService.startExam(id));
    }

    @RequireRole("STUDENT")
    @PostMapping("/submit")
    public Result<?> submit(@RequestBody Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> answers = (List<Map<String, Object>>) body.get("answers");
        return Result.ok(examService.submitExam(Long.valueOf(String.valueOf(body.get("recordId"))), answers));
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @GetMapping("/{id}/records")
    public Result<?> records(@PathVariable Long id) {
        return Result.ok(examService.records(id));
    }

    @RequireRole
    @GetMapping("/record/{recordId}")
    public Result<?> recordDetail(@PathVariable Long recordId) {
        return Result.ok(examService.recordDetail(recordId));
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @PostMapping("/record/{recordId}/grade")
    public Result<?> grade(@PathVariable Long recordId, @RequestBody Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> scores = (List<Map<String, Object>>) body.get("scores");
        return Result.ok(examService.gradeExam(recordId, scores));
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @GetMapping("/{id}/analysis")
    public Result<?> analysis(@PathVariable Long id) {
        return Result.ok(examService.analysis(id));
    }
}
