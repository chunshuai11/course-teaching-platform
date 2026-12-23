package com.tpt.controller;

import com.tpt.common.RequireRole;
import com.tpt.common.Result;
import com.tpt.service.KnowledgeService;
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
 * 课程知识图谱接口
 */
@RestController
@RequestMapping("/api/knowledge")
public class KnowledgeController {

    private final KnowledgeService knowledgeService;

    public KnowledgeController(KnowledgeService knowledgeService) {
        this.knowledgeService = knowledgeService;
    }

    // ---- 章节 ----

    @RequireRole
    @GetMapping("/chapter/list")
    public Result<?> chapterList(@RequestParam Long courseId,
                                 @RequestParam(required = false) String keyword) {
        return Result.ok(knowledgeService.chapterList(courseId, keyword));
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @PostMapping("/chapter")
    public Result<Long> createChapter(@RequestBody Map<String, Object> body) {
        return Result.ok(knowledgeService.saveChapter(null, body));
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @PutMapping("/chapter/{id}")
    public Result<Void> updateChapter(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        knowledgeService.saveChapter(id, body);
        return Result.ok();
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @DeleteMapping("/chapter/{id}")
    public Result<Void> deleteChapter(@PathVariable Long id) {
        knowledgeService.deleteChapter(id);
        return Result.ok();
    }

    // ---- 知识点 ----

    @RequireRole
    @GetMapping("/point/list")
    public Result<?> pointList(@RequestParam Long courseId,
                               @RequestParam(required = false) Long chapterId,
                               @RequestParam(required = false) String keyword) {
        return Result.ok(knowledgeService.pointList(courseId, chapterId, keyword));
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @PostMapping("/point")
    public Result<Long> createPoint(@RequestBody Map<String, Object> body) {
        return Result.ok(knowledgeService.savePoint(null, body));
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @PutMapping("/point/{id}")
    public Result<Void> updatePoint(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        knowledgeService.savePoint(id, body);
        return Result.ok();
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @DeleteMapping("/point/{id}")
    public Result<Void> deletePoint(@PathVariable Long id) {
        knowledgeService.deletePoint(id);
        return Result.ok();
    }

    @RequireRole
    @GetMapping("/graph")
    public Result<?> graph(@RequestParam Long courseId) {
        return Result.ok(knowledgeService.graph(courseId));
    }

    @RequireRole
    @GetMapping("/point/{kpId}/links")
    public Result<?> pointLinks(@PathVariable Long kpId) {
        return Result.ok(knowledgeService.pointLinks(kpId));
    }
}
