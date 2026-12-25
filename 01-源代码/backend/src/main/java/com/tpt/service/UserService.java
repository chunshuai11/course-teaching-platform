package com.tpt.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tpt.common.BusinessException;
import com.tpt.entity.User;
import com.tpt.mapper.UserMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 用户管理服务
 */
@Service
public class UserService {

    private final UserMapper userMapper;
    private final AuthService authService;

    public UserService(UserMapper userMapper, AuthService authService) {
        this.userMapper = userMapper;
        this.authService = authService;
    }

    public Map<String, Object> page(long page, long size, String role, String keyword) {
        LambdaQueryWrapper<User> qw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(role)) {
            qw.eq(User::getRole, role);
        }
        if (StringUtils.isNotBlank(keyword)) {
            qw.and(w -> w.like(User::getUsername, keyword)
                    .or().like(User::getRealName, keyword)
                    .or().like(User::getStudentNo, keyword));
        }
        qw.orderByDesc(User::getCreatedAt);
        Page<User> p = userMapper.selectPage(new Page<>(page, size), qw);
        Map<String, Object> res = new HashMap<>();
        res.put("total", p.getTotal());
        res.put("list", p.getRecords());
        return res;
    }

    public void createTeacher(Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        if (StringUtils.isBlank(username) || StringUtils.isBlank(password)) {
            throw new BusinessException(400, "用户名和密码不能为空");
        }
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (count > 0) {
            throw new BusinessException(400, "用户名已存在");
        }
        User u = new User();
        u.setUsername(username.trim());
        u.setPassword(authService.encode(password));
        u.setRealName(StringUtils.defaultIfBlank(body.get("realName"), username));
        u.setRole("TEACHER");
        u.setStatus(1);
        u.setEmail(body.get("email"));
        u.setPhone(body.get("phone"));
        userMapper.insert(u);
    }

    public void toggleStatus(Long id, Integer status) {
        User u = userMapper.selectById(id);
        if (u == null) {
            throw new BusinessException(404, "用户不存在");
        }
        if ("ADMIN".equals(u.getRole()) && status == 0) {
            throw new BusinessException(400, "不能禁用管理员账号");
        }
        u.setStatus(status);
        userMapper.updateById(u);
    }

    /** 重置密码：不指定新密码时重置为默认密码 123456 */
    public String resetPassword(Long id, String newPassword) {
        User u = userMapper.selectById(id);
        if (u == null) {
            throw new BusinessException(404, "用户不存在");
        }
        String pwd = newPassword;
        if (pwd == null || pwd.trim().isEmpty()) {
            pwd = "123456";
        } else if (pwd.length() < 6) {
            throw new BusinessException(400, "新密码长度至少6位");
        }
        u.setPassword(authService.encode(pwd));
        userMapper.updateById(u);
        return pwd;
    }

    /** 教师下拉列表 */
    public List<User> teacherList() {
        return userMapper.selectList(new LambdaQueryWrapper<User>()
                .eq(User::getRole, "TEACHER")
                .eq(User::getStatus, 1)
                .orderByAsc(User::getId));
    }

    /** id -> 用户映射 */
    public Map<Long, User> userMap(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new HashMap<>();
        }
        List<User> list = userMapper.selectBatchIds(ids);
        return list.stream().collect(Collectors.toMap(User::getId, u -> u));
    }
}
