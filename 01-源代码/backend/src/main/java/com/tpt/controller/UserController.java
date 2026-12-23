package com.tpt.controller;

import com.tpt.common.RequireRole;
import com.tpt.common.Result;
import com.tpt.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 用户管理接口(管理员)
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @RequireRole("ADMIN")
    @GetMapping("/list")
    public Result<?> list(@RequestParam(defaultValue = "1") long page,
                          @RequestParam(defaultValue = "10") long size,
                          @RequestParam(required = false) String role,
                          @RequestParam(required = false) String keyword) {
        return Result.ok(userService.page(page, size, role, keyword));
    }

    @RequireRole("ADMIN")
    @PostMapping("/teacher")
    public Result<Void> createTeacher(@RequestBody Map<String, String> body) {
        userService.createTeacher(body);
        return Result.ok();
    }

    @RequireRole("ADMIN")
    @PutMapping("/status")
    public Result<Void> toggleStatus(@RequestBody Map<String, Object> body) {
        userService.toggleStatus(Long.valueOf(String.valueOf(body.get("id"))),
                Integer.valueOf(String.valueOf(body.get("status"))));
        return Result.ok();
    }

    @RequireRole("ADMIN")
    @PutMapping("/resetPassword")
    public Result<Void> resetPassword(@RequestBody Map<String, String> body) {
        userService.resetPassword(Long.valueOf(body.get("id")), body.get("newPassword"));
        return Result.ok();
    }

    /** 教师下拉列表(教师/管理员可用) */
    @RequireRole
    @GetMapping("/teachers")
    public Result<?> teachers() {
        return Result.ok(userService.teacherList());
    }
}
