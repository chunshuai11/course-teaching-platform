package com.tpt.controller;

import com.tpt.common.BusinessException;
import com.tpt.common.RequireRole;
import com.tpt.common.Result;
import com.tpt.service.AuthService;
import com.tpt.service.OpLogService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.util.Map;

/**
 * 认证接口
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    public static class LoginDTO {
        @NotBlank(message = "用户名不能为空")
        public String username;
        @NotBlank(message = "密码不能为空")
        public String password;
    }

    private final AuthService authService;
    private final OpLogService opLogService;

    public AuthController(AuthService authService, OpLogService opLogService) {
        this.authService = authService;
        this.opLogService = opLogService;
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginDTO dto, HttpServletRequest request) {
        Map<String, Object> data;
        try {
            data = authService.login(dto.username, dto.password);
        } catch (BusinessException e) {
            opLogService.recordAuth(request, dto.username, null, "认证", "登录失败", e.getMessage());
            throw e;
        }
        com.tpt.entity.User u = (com.tpt.entity.User) data.get("user");
        opLogService.recordAuth(request, dto.username, u.getRole(), "认证", "登录成功", "登录成功");
        return Result.ok(data);
    }

    @PostMapping("/register")
    public Result<Void> register(@RequestBody Map<String, String> body, HttpServletRequest request) {
        authService.register(body);
        opLogService.recordAuth(request, body.get("username"), "TEACHER", "认证", "教师注册",
                "教师账号注册成功：" + body.get("realName"));
        return Result.ok();
    }

    @RequireRole
    @GetMapping("/me")
    public Result<?> me() {
        return Result.ok(authService.me());
    }

    @RequireRole
    @PutMapping("/password")
    public Result<Void> changePassword(@RequestBody Map<String, String> body, HttpServletRequest request) {
        authService.changePassword(body.get("oldPassword"), body.get("newPassword"));
        opLogService.record(request, "认证", "修改密码", "修改了自己的登录密码");
        return Result.ok();
    }

    @RequireRole
    @PutMapping("/profile")
    public Result<?> updateProfile(@RequestBody Map<String, String> body) {
        return Result.ok(authService.updateProfile(body));
    }
}
