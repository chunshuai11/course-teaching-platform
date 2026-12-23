package com.tpt.common;

/**
 * 当前登录用户 ThreadLocal
 */
public class UserContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        LoginUser u = HOLDER.get();
        if (u == null) {
            throw new BusinessException(401, "未登录或登录已过期");
        }
        return u;
    }

    public static Long userId() {
        return get().getId();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
