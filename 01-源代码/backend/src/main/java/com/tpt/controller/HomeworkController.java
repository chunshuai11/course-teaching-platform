package com.tpt.controller;

import com.tpt.common.RequireRole;
import com.tpt.common.Result;
import com.tpt.service.HomeworkService;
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
import java.math.BigDecimal;
import java.util.Map;

/**
 * 作业管理接口
 */
@RestController
@RequestMapping("/api/homework")
public class HomeworkController {

    private final HomeworkService homeworkService;
    private final OpLogService opLogService;

    public HomeworkController(HomeworkService homeworkService, OpLogService opLogService) {
        this.homeworkService = homeworkService;
        this.opLogService = opLogService;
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

    @RequireRole("TEACHER")
    @PostMapping
    public Result<Long> create(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long id = homeworkService.save(null, body);
        opLogService.record(request, "作业管理", "布置作业", "布置作业：" + body.get("title"));
        return Result.ok(id);
    }

    @RequireRole("TEACHER")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Map<String, Object> body, HttpServletRequest request) {
        homeworkService.save(id, body);
        opLogService.record(request, "作业管理", "编辑作业", "编辑作业ID=" + id + "：" + body.get("title"));
        return Result.ok();
    }

    @RequireRole("TEACHER")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        homeworkService.delete(id);
        opLogService.record(request, "作业管理", "删除作业", "删除作业ID=" + id);
        return Result.ok();
    }

    @RequireRole("STUDENT")
    @PostMapping("/submit")
    public Result<Void> submit(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        homeworkService.submit(Long.valueOf(String.valueOf(body.get("homeworkId"))),
                body.get("content") == null ? null : String.valueOf(body.get("content")),
                body.get("attachments") == null ? null : String.valueOf(body.get("attachments")));
        opLogService.record(request, "作业管理", "提交作业", "提交作业ID=" + body.get("homeworkId"));
        return Result.ok();
    }

    @RequireRole("TEACHER")
    @PostMapping("/grade")
    public Result<Void> grade(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        homeworkService.grade(Long.valueOf(String.valueOf(body.get("submissionId"))),
                body.get("score") == null ? null : new BigDecimal(String.valueOf(body.get("score"))),
                body.get("comment") == null ? null : String.valueOf(body.get("comment")));
        opLogService.record(request, "作业管理", "批改作业",
                "批改提交ID=" + body.get("submissionId") + "，得分" + body.get("score"));
        return Result.ok();
    }
}
