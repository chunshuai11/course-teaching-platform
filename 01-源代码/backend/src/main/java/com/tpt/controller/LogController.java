package com.tpt.controller;

import com.tpt.common.RequireRole;
import com.tpt.common.Result;
import com.tpt.service.OpLogService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 操作日志接口(管理员)
 */
@RestController
@RequestMapping("/api/log")
public class LogController {

    private final OpLogService opLogService;

    public LogController(OpLogService opLogService) {
        this.opLogService = opLogService;
    }

    @RequireRole("ADMIN")
    @GetMapping("/list")
    public Result<?> list(@RequestParam(required = false) String module,
                          @RequestParam(required = false) String keyword,
                          @RequestParam(defaultValue = "1") long page,
                          @RequestParam(defaultValue = "15") long size) {
        return Result.ok(opLogService.page(module, keyword, page, size));
    }
}
