package com.example.labequipmentbookingsystem.security;

/**
 * 当前登录用户信息，由 JWT 过滤器解析后放入线程上下文。
 */
public record CurrentUser(Long id, String username, String realName, String role) {
}
