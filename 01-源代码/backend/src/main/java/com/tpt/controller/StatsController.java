package com.tpt.controller;

import com.tpt.common.RequireRole;
import com.tpt.common.Result;
import com.tpt.common.UserContext;
import com.tpt.service.StatsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 数据统计接口
 */
@RestController
@RequestMapping("/api/stats")
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @RequireRole
    @GetMapping("/dashboard")
    public Result<?> dashboard() {
        String role = UserContext.get().getRole();
        if ("ADMIN".equals(role)) {
            return Result.ok(statsService.adminDashboard());
        }
        if ("TEACHER".equals(role)) {
            return Result.ok(statsService.teacherDashboard());
        }
        return Result.ok(statsService.studentDashboard());
    }
}
