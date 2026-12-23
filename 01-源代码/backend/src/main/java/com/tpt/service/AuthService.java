package com.tpt.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tpt.common.BusinessException;
import com.tpt.common.JwtUtil;
import com.tpt.common.UserContext;
import com.tpt.entity.User;
import com.tpt.mapper.UserMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证服务：登录 / 教师注册 / 个人信息 / 修改密码
 */
@Service
public class AuthService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthService(UserMapper userMapper, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.jwtUtil = jwtUtil;
    }

    public String encode(String raw) {
        return encoder.encode(raw);
    }

    public boolean matches(String raw, String encoded) {
        return encoder.matches(raw, encoded);
    }

    public Map<String, Object> login(String username, String password) {
        User u = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (u == null || !encoder.matches(password, u.getPassword())) {
            throw new BusinessException(400, "用户名或密码错误");
        }
        if (u.getStatus() != null && u.getStatus() == 0) {
            throw new BusinessException(403, "账号已被禁用，请联系管理员");
        }
        String token = jwtUtil.generate(u.getId(), u.getUsername(), u.getRole());
        Map<String, Object> res = new HashMap<>();
        res.put("token", token);
        res.put("user", u);
        return res;
    }

    public void register(Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        String realName = body.get("realName");
        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            throw new BusinessException(400, "用户名和密码不能为空");
        }
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (count > 0) {
            throw new BusinessException(400, "用户名已存在");
        }
        if (password.length() < 6) {
            throw new BusinessException(400, "密码长度至少6位");
        }
        User u = new User();
        u.setUsername(username.trim());
        u.setPassword(encoder.encode(password));
        u.setRealName(realName == null || realName.trim().isEmpty() ? username : realName.trim());
        u.setRole("TEACHER");
        u.setStatus(1);
        u.setEmail(body.get("email"));
        u.setPhone(body.get("phone"));
        userMapper.insert(u);
    }

    public User me() {
        return userMapper.selectById(UserContext.userId());
    }

    public void changePassword(String oldPassword, String newPassword) {
        if (newPassword == null || newPassword.length() < 6) {
            throw new BusinessException(400, "新密码长度至少6位");
        }
        User u = userMapper.selectById(UserContext.userId());
        if (!encoder.matches(oldPassword, u.getPassword())) {
            throw new BusinessException(400, "原密码错误");
        }
        u.setPassword(encoder.encode(newPassword));
        userMapper.updateById(u);
    }

    public User updateProfile(Map<String, String> body) {
        User u = userMapper.selectById(UserContext.userId());
        if (body.containsKey("realName")) {
            u.setRealName(body.get("realName"));
        }
        if (body.containsKey("email")) {
            u.setEmail(body.get("email"));
        }
        if (body.containsKey("phone")) {
            u.setPhone(body.get("phone"));
        }
        if (body.containsKey("avatar")) {
            u.setAvatar(body.get("avatar"));
        }
        userMapper.updateById(u);
        return u;
    }
}
