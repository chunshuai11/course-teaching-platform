package com.tpt.controller;

import com.tpt.common.RequireRole;
import com.tpt.common.Result;
import com.tpt.service.OpLogService;
import com.tpt.service.QuestionService;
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
 * 题型和题库管理接口
 */
@RestController
@RequestMapping("/api/question")
public class QuestionController {

    private final QuestionService questionService;
    private final OpLogService opLogService;

    public QuestionController(QuestionService questionService, OpLogService opLogService) {
        this.questionService = questionService;
        this.opLogService = opLogService;
    }

    // ---- 题型 ----

    @RequireRole
    @GetMapping("/type/list")
    public Result<?> typeList(@RequestParam Long courseId) {
        return Result.ok(questionService.typeList(courseId));
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @PostMapping("/type")
    public Result<Long> createType(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long id = questionService.saveType(null,
                Long.valueOf(String.valueOf(body.get("courseId"))), body);
        opLogService.record(request, "题库管理", "新增题型", "新增题型：" + body.get("name"));
        return Result.ok(id);
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @PutMapping("/type/{id}")
    public Result<Void> updateType(@PathVariable Long id, @RequestBody Map<String, Object> body, HttpServletRequest request) {
        questionService.saveType(id, Long.valueOf(String.valueOf(body.get("courseId"))), body);
        opLogService.record(request, "题库管理", "编辑题型", "编辑题型ID=" + id + "：" + body.get("name"));
        return Result.ok();
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @DeleteMapping("/type/{id}")
    public Result<Void> deleteType(@PathVariable Long id, HttpServletRequest request) {
        questionService.deleteType(id);
        opLogService.record(request, "题库管理", "删除题型", "删除题型ID=" + id);
        return Result.ok();
    }

    // ---- 题目 ----

    @RequireRole
    @GetMapping("/list")
    public Result<?> list(@RequestParam Long courseId,
                          @RequestParam(required = false) Long typeId,
                          @RequestParam(required = false) String keyword,
                          @RequestParam(required = false) Integer difficulty,
                          @RequestParam(defaultValue = "1") long page,
                          @RequestParam(defaultValue = "10") long size) {
        return Result.ok(questionService.questionPage(courseId, typeId, keyword, difficulty, page, size));
    }

    @RequireRole
    @GetMapping("/{id}")
    public Result<?> get(@PathVariable Long id) {
        return Result.ok(questionService.get(id));
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @PostMapping
    public Result<Long> create(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long id = questionService.save(null, body);
        opLogService.record(request, "题库管理", "添加题目", "添加题目ID=" + id);
        return Result.ok(id);
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Map<String, Object> body, HttpServletRequest request) {
        questionService.save(id, body);
        opLogService.record(request, "题库管理", "编辑题目", "编辑题目ID=" + id);
        return Result.ok();
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        questionService.delete(id);
        opLogService.record(request, "题库管理", "删除题目", "删除题目ID=" + id);
        return Result.ok();
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @PostMapping("/batchDelete")
    public Result<Void> batchDelete(@RequestBody Map<String, List<Long>> body, HttpServletRequest request) {
        List<Long> ids = body.get("ids");
        questionService.batchDelete(ids);
        opLogService.record(request, "题库管理", "批量删除题目", "批量删除题目" + (ids == null ? 0 : ids.size()) + "道");
        return Result.ok();
    }
}
