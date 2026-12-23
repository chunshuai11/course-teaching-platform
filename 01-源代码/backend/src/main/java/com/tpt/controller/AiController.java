package com.tpt.controller;

import com.tpt.common.RequireRole;
import com.tpt.common.Result;
import com.tpt.entity.AiSession;
import com.tpt.service.AiService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * AI助教接口
 */
@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @RequireRole
    @GetMapping("/session/list")
    public Result<?> sessions() {
        return Result.ok(aiService.sessionList());
    }

    @RequireRole
    @PostMapping("/session")
    public Result<AiSession> createSession(@RequestBody Map<String, Object> body) {
        return Result.ok(aiService.createSession(
                body.get("title") == null ? null : String.valueOf(body.get("title")),
                body.get("courseId") == null ? null : Long.valueOf(String.valueOf(body.get("courseId"))),
                body.get("homeworkId") == null ? null : Long.valueOf(String.valueOf(body.get("homeworkId")))));
    }

    @RequireRole
    @GetMapping("/session/{id}/messages")
    public Result<?> messages(@PathVariable Long id) {
        return Result.ok(aiService.messages(id));
    }

    @RequireRole
    @PostMapping("/chat")
    public Result<?> chat(@RequestBody Map<String, Object> body) {
        return Result.ok(aiService.chat(
                Long.valueOf(String.valueOf(body.get("sessionId"))),
                body.get("message") == null ? null : String.valueOf(body.get("message"))));
    }

    /** 作业一键AI解析 */
    @RequireRole("STUDENT")
    @PostMapping("/analyze")
    public Result<?> analyze(@RequestBody Map<String, Object> body) {
        return Result.ok(aiService.analyzeHomework(Long.valueOf(String.valueOf(body.get("homeworkId")))));
    }
}
