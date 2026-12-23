package com.tpt.controller;

import com.tpt.common.RequireRole;
import com.tpt.common.Result;
import com.tpt.service.ExperimentService;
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
 * 实验和在线评测接口
 */
@RestController
@RequestMapping("/api/experiment")
public class ExperimentController {

    private final ExperimentService experimentService;

    public ExperimentController(ExperimentService experimentService) {
        this.experimentService = experimentService;
    }

    @RequireRole
    @GetMapping("/list")
    public Result<?> list(@RequestParam(required = false) Long courseId,
                          @RequestParam(defaultValue = "1") long page,
                          @RequestParam(defaultValue = "10") long size) {
        return Result.ok(experimentService.page(courseId, page, size));
    }

    @RequireRole
    @GetMapping("/{id}")
    public Result<?> detail(@PathVariable Long id) {
        return Result.ok(experimentService.detail(id));
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @PostMapping
    public Result<Long> create(@RequestBody Map<String, Object> body) {
        return Result.ok(experimentService.save(null, body));
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        experimentService.save(id, body);
        return Result.ok();
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        experimentService.delete(id);
        return Result.ok();
    }

    /** 运行代码并评测 */
    @RequireRole
    @PostMapping("/{id}/run")
    public Result<?> run(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        boolean save = body.get("save") != null && Boolean.parseBoolean(String.valueOf(body.get("save")));
        return Result.ok(experimentService.run(id,
                body.get("code") == null ? null : String.valueOf(body.get("code")), save));
    }
}
