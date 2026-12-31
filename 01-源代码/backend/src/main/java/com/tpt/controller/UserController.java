package com.tpt.controller;

import com.tpt.common.RequireRole;
import com.tpt.common.Result;
import com.tpt.service.OpLogService;
import com.tpt.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户管理接口(管理员)
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;
    private final OpLogService opLogService;

    public UserController(UserService userService, OpLogService opLogService) {
        this.userService = userService;
        this.opLogService = opLogService;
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
    public Result<Void> createTeacher(@RequestBody Map<String, String> body, HttpServletRequest request) {
        userService.createTeacher(body);
        opLogService.record(request, "用户管理", "新增教师",
                "新增教师账号：" + body.get("username") + "(" + body.get("realName") + ")");
        return Result.ok();
    }

    @RequireRole("ADMIN")
    @PutMapping("/status")
    public Result<Void> toggleStatus(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long id = Long.valueOf(String.valueOf(body.get("id")));
        Integer status = Integer.valueOf(String.valueOf(body.get("status")));
        userService.toggleStatus(id, status);
        opLogService.record(request, "用户管理", status == 1 ? "启用账号" : "禁用账号",
                "用户ID=" + id + " 被" + (status == 1 ? "启用" : "禁用"));
        return Result.ok();
    }

    @RequireRole("ADMIN")
    @PutMapping("/resetPassword")
    public Result<Map<String, String>> resetPassword(@RequestBody Map<String, String> body, HttpServletRequest request) {
        Long id = Long.valueOf(body.get("id"));
        String newPwd = userService.resetPassword(id, body.get("newPassword"));
        opLogService.record(request, "用户管理", "重置密码",
                "用户ID=" + id + " 的密码已重置" + (body.get("newPassword") == null || body.get("newPassword").trim().isEmpty()
                        ? "为默认密码" : ""));
        Map<String, String> res = new HashMap<>();
        res.put("newPassword", newPwd);
        return Result.ok(res);
    }

    /** 教师下拉列表(教师/管理员可用) */
    @RequireRole({"TEACHER", "ADMIN"})
    @GetMapping("/teachers")
    public Result<?> teachers() {
        return Result.ok(userService.teacherList());
    }
}
