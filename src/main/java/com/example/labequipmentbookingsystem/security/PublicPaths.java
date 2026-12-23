package com.example.labequipmentbookingsystem.security;

import java.util.Set;

/**
 * 无需登录即可访问的 API 路径。
 */
public final class PublicPaths {

    private static final Set<String> PUBLIC_PATHS = Set.of(
            "/api/auth/login",
            "/api/auth/register"
    );

    private PublicPaths() {
    }

    public static boolean isPublic(String path) {
        return PUBLIC_PATHS.contains(normalize(path));
    }

    public static String normalize(String path) {
        if (path == null || path.isEmpty()) {
            return "/";
        }
        if (path.length() > 1 && path.endsWith("/")) {
            return path.substring(0, path.length() - 1);
        }
        return path;
    }
}
