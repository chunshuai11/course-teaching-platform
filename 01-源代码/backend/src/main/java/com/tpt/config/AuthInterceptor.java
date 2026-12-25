package com.tpt.config;

import com.tpt.common.BusinessException;
import com.tpt.common.JwtUtil;
import com.tpt.common.LoginUser;
import com.tpt.common.RequireRole;
import com.tpt.common.UserContext;
import com.tpt.entity.User;
import com.tpt.mapper.UserMapper;
import io.jsonwebtoken.Claims;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 登录鉴权 + 角色校验 + 账号状态校验拦截器
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final UserMapper userMapper;

    public AuthInterceptor(JwtUtil jwtUtil, UserMapper userMapper) {
        this.jwtUtil = jwtUtil;
        this.userMapper = userMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        HandlerMethod hm = (HandlerMethod) handler;
        RequireRole rr = hm.getMethodAnnotation(RequireRole.class);
        if (rr == null) {
            rr = hm.getBeanType().getAnnotation(RequireRole.class);
        }
        if (rr == null) {
            return true;
        }
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        if (token == null || token.isEmpty()) {
            throw new BusinessException(401, "未登录或登录已过期");
        }
        try {
            Claims claims = jwtUtil.parse(token);
            Long userId = Long.valueOf(claims.getSubject());
            // 校验账号当前状态：被禁用后即使持有有效令牌也立即失效
            User dbUser = userMapper.selectById(userId);
            if (dbUser == null) {
                throw new BusinessException(401, "账号不存在或已被删除");
            }
            if (dbUser.getStatus() != null && dbUser.getStatus() == 0) {
                throw new BusinessException(403, "账号已被禁用，请联系管理员");
            }
            LoginUser lu = new LoginUser();
            lu.setId(userId);
            lu.setUsername(dbUser.getUsername());
            lu.setRole(dbUser.getRole());
            UserContext.set(lu);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(401, "未登录或登录已过期");
        }
        if (rr.value().length > 0) {
            String role = UserContext.get().getRole();
            for (String r : rr.value()) {
                if (r.equals(role)) {
                    return true;
                }
            }
            throw new BusinessException(403, "无权限执行该操作");
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }
}
