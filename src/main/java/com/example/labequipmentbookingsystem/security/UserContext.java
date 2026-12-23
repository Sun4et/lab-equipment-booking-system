package com.example.labequipmentbookingsystem.security;

/**
 * 基于 ThreadLocal 的当前登录用户上下文。
 */
public final class UserContext {

    private static final ThreadLocal<CurrentUser> HOLDER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(CurrentUser user) {
        HOLDER.set(user);
    }

    public static CurrentUser get() {
        return HOLDER.get();
    }

    public static CurrentUser require() {
        CurrentUser user = HOLDER.get();
        if (user == null) {
            throw new IllegalStateException("当前请求未经过身份认证");
        }
        return user;
    }

    public static void clear() {
        HOLDER.remove();
    }
}
