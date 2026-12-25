package com.tpt.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tpt.common.UserContext;
import com.tpt.entity.OpLog;
import com.tpt.mapper.OpLogMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 操作日志服务：记录关键业务操作，供管理员审计
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OpLogService {

    private final OpLogMapper opLogMapper;

    /** 记录当前登录用户的操作 */
    public void record(HttpServletRequest request, String module, String action, String detail) {
        OpLog l = new OpLog();
        l.setUserId(UserContext.userId());
        l.setUsername(UserContext.get().getUsername());
        l.setRole(UserContext.get().getRole());
        l.setModule(module);
        l.setAction(action);
        l.setDetail(abbreviate(detail));
        l.setIp(remoteIp(request));
        l.setCreatedAt(LocalDateTime.now());
        try {
            opLogMapper.insert(l);
        } catch (Exception e) {
            log.warn("操作日志写入失败: {}", e.getMessage());
        }
    }

    /** 记录未登录(或登录过程中)的事件，如登录成功/失败 */
    public void recordAuth(HttpServletRequest request, String username, String role,
                           String module, String action, String detail) {
        OpLog l = new OpLog();
        l.setUsername(username);
        l.setRole(role);
        l.setModule(module);
        l.setAction(action);
        l.setDetail(abbreviate(detail));
        l.setIp(remoteIp(request));
        l.setCreatedAt(LocalDateTime.now());
        try {
            opLogMapper.insert(l);
        } catch (Exception e) {
            log.warn("操作日志写入失败: {}", e.getMessage());
        }
    }

    /** 管理员分页查询日志 */
    public Map<String, Object> page(String module, String keyword, long page, long size) {
        LambdaQueryWrapper<OpLog> qw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(module)) {
            qw.eq(OpLog::getModule, module);
        }
        if (StringUtils.isNotBlank(keyword)) {
            qw.and(w -> w.like(OpLog::getUsername, keyword)
                    .or().like(OpLog::getAction, keyword)
                    .or().like(OpLog::getDetail, keyword));
        }
        qw.orderByDesc(OpLog::getId);
        Page<OpLog> p = opLogMapper.selectPage(new Page<>(page, size), qw);
        Map<String, Object> res = new HashMap<>();
        res.put("total", p.getTotal());
        res.put("list", p.getRecords());
        return res;
    }

    private String remoteIp(HttpServletRequest request) {
        if (request == null) {
            return "";
        }
        String ip = request.getHeader("X-Forwarded-For");
        if (StringUtils.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (StringUtils.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip == null ? "" : ip;
    }

    private String abbreviate(String s) {
        if (s == null) {
            return null;
        }
        String plain = s.replaceAll("<[^>]+>", "");
        return plain.length() > 500 ? plain.substring(0, 500) : plain;
    }
}
