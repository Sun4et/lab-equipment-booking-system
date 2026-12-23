package com.example.labequipmentbookingsystem.security;

import com.example.labequipmentbookingsystem.common.Constants;
import com.example.labequipmentbookingsystem.common.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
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
 * 鉴权过滤器：在认证过滤器之后执行，按请求路径进行基于角色的访问控制。
 * <ul>
 *     <li>/api/admin/**     仅 ADMIN</li>
 *     <li>/api/approvals/** TEACHER 或 ADMIN</li>
 *     <li>其余已认证 API 登录用户均可访问</li>
 * </ul>
 */
@Component
@Order(2)
public class RoleAuthorizationFilter extends OncePerRequestFilter {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String path = PublicPaths.normalize(request.getRequestURI());
        if (!path.startsWith("/api/") || "OPTIONS".equalsIgnoreCase(request.getMethod()) || PublicPaths.isPublic(path)) {
            filterChain.doFilter(request, response);
            return;
        }

        CurrentUser currentUser = UserContext.get();
        if (currentUser == null) {
            writeError(response, 401, "未登录，请先登录");
            return;
        }

        if (isAdminPath(path) && !Constants.ROLE_ADMIN.equals(currentUser.role())) {
            writeError(response, 403, "权限不足，仅管理员可以访问该功能");
            return;
        }
        if (isApprovalPath(path) && !Constants.isTeacherOrAdmin(currentUser.role())) {
            writeError(response, 403, "权限不足，仅教师或管理员可以审批预约");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private boolean isAdminPath(String path) {
        return "/api/admin".equals(path) || path.startsWith("/api/admin/");
    }

    private boolean isApprovalPath(String path) {
        return "/api/approvals".equals(path) || path.startsWith("/api/approvals/");
    }

    private void writeError(HttpServletResponse response, int code, String message) throws IOException {
        response.setStatus(code);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(Result.error(code, message)));
    }
}
