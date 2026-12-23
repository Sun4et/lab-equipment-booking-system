package com.example.labequipmentbookingsystem.security;

import com.example.labequipmentbookingsystem.common.Constants;
import com.example.labequipmentbookingsystem.common.Result;
import com.example.labequipmentbookingsystem.entity.User;
import com.example.labequipmentbookingsystem.mapper.UserMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 认证过滤器：解析 Authorization 请求头中的 JWT，校验令牌与用户状态，
 * 并将当前用户信息写入线程上下文。
 */
@Component
@Order(1)
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserMapper userMapper;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public JwtAuthenticationFilter(JwtUtil jwtUtil, UserMapper userMapper) {
        this.jwtUtil = jwtUtil;
        this.userMapper = userMapper;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String path = PublicPaths.normalize(request.getRequestURI());
        String method = request.getMethod();

        // 非 API 请求、跨域预检请求、登录注册接口直接放行
        if (!path.startsWith("/api/") || "OPTIONS".equalsIgnoreCase(method) || PublicPaths.isPublic(path)) {
            filterChain.doFilter(request, response);
            return;
        }

        String header = request.getHeader("Authorization");
        if (header == null || !header.regionMatches(true, 0, "Bearer ", 0, 7)) {
            writeError(response, 401, "未登录，请先登录");
            return;
        }

        String token = header.substring(7).trim();
        if (token.isEmpty()) {
            writeError(response, 401, "未登录，请先登录");
            return;
        }

        try {
            Claims claims = jwtUtil.parseToken(token);
            Object uid = claims.get("uid");
            if (uid == null) {
                writeError(response, 401, "无效的登录凭证，请重新登录");
                return;
            }
            User user = userMapper.selectById(Long.valueOf(String.valueOf(uid)));
            if (user == null) {
                writeError(response, 401, "用户不存在或已被删除");
                return;
            }
            if (user.getStatus() == null || user.getStatus() != 1) {
                writeError(response, 401, "账号已被禁用，请联系管理员");
                return;
            }
            // 用户角色以数据库为准，管理员修改角色后立即生效
            UserContext.set(new CurrentUser(user.getId(), user.getUsername(), user.getRealName(), user.getRole()));
            filterChain.doFilter(request, response);
        } catch (ExpiredJwtException e) {
            writeError(response, 401, "登录已过期，请重新登录");
        } catch (JwtException | IllegalArgumentException e) {
            writeError(response, 401, "无效的登录凭证，请重新登录");
        } finally {
            UserContext.clear();
        }
    }

    private void writeError(HttpServletResponse response, int code, String message) throws IOException {
        response.setStatus(code);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(Result.error(code, message)));
    }
}
