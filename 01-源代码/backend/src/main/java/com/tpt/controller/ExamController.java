package com.tpt.controller;

import com.tpt.common.RequireRole;
import com.tpt.common.Result;
import com.tpt.service.ExamService;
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
import java.util.List;
import java.util.Map;

/**
 * 考试管理接口
 */
@RestController
@RequestMapping("/api/exam")
public class ExamController {

    private final ExamService examService;
    private final OpLogService opLogService;

    public ExamController(ExamService examService, OpLogService opLogService) {
        this.examService = examService;
        this.opLogService = opLogService;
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
    public Result<Long> create(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long id = examService.save(null, body);
        opLogService.record(request, "考试管理", "创建考试", "创建考试：" + body.get("title"));
        return Result.ok(id);
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Map<String, Object> body, HttpServletRequest request) {
        examService.save(id, body);
        opLogService.record(request, "考试管理", "编辑考试", "编辑考试ID=" + id + "：" + body.get("title"));
        return Result.ok();
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        examService.delete(id);
        opLogService.record(request, "考试管理", "删除考试", "删除考试ID=" + id);
        return Result.ok();
    }

    @RequireRole("STUDENT")
    @PostMapping("/{id}/start")
    public Result<?> start(@PathVariable Long id, HttpServletRequest request) {
        Result<?> r = Result.ok(examService.startExam(id));
        opLogService.record(request, "考试管理", "开始考试", "开始考试ID=" + id);
        return r;
    }

    @RequireRole("STUDENT")
    @PostMapping("/submit")
    public Result<?> submit(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> answers = (List<Map<String, Object>>) body.get("answers");
        Result<?> r = Result.ok(examService.submitExam(Long.valueOf(String.valueOf(body.get("recordId"))), answers));
        opLogService.record(request, "考试管理", "交卷", "交卷，考试记录ID=" + body.get("recordId"));
        return r;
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
    public Result<?> grade(@PathVariable Long recordId, @RequestBody Map<String, Object> body, HttpServletRequest request) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> scores = (List<Map<String, Object>>) body.get("scores");
        Result<?> r = Result.ok(examService.gradeExam(recordId, scores));
        opLogService.record(request, "考试管理", "批改试卷", "批改考试记录ID=" + recordId);
        return r;
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @GetMapping("/{id}/analysis")
    public Result<?> analysis(@PathVariable Long id) {
        return Result.ok(examService.analysis(id));
    }
}
