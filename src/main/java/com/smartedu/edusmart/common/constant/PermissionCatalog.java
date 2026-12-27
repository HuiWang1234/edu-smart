package com.smartedu.edusmart.common.constant;

import java.util.List;
import java.util.Map;

/**
 * 角色权限目录（系统级支撑的唯一真源，与 static/common/js/layout.js 菜单 key 对应）。
 * 权限按角色固定：用户 role_id → role_code → 可访问路径与菜单，不额外建权限表。
 */
public final class PermissionCatalog {

    private static final Map<String, List<String>> API_PREFIXES = Map.of(
            Dict.RoleCode.ADMIN, List.of("/api/admin/"),
            Dict.RoleCode.TEACHER, List.of("/api/teacher/"),
            Dict.RoleCode.STUDENT, List.of("/api/student/")
    );

    private static final Map<String, String> PAGE_PREFIXES = Map.of(
            Dict.RoleCode.ADMIN, "/admin/",
            Dict.RoleCode.TEACHER, "/teacher/",
            Dict.RoleCode.STUDENT, "/student/"
    );

    private static final Map<String, List<String>> MENU_KEYS = Map.of(
            Dict.RoleCode.ADMIN, List.of("home", "audit", "account", "student", "notice", "template", "config", "class", "profile"),
            Dict.RoleCode.TEACHER, List.of("home", "class", "import", "course", "homework", "qb",
                    "exam", "lab", "kg", "notice", "profile"),
            Dict.RoleCode.STUDENT, List.of("home", "course", "homework", "exam", "ai",
                    "lab", "kg", "notice", "profile", "center")
    );

    private PermissionCatalog() {
    }

    public static List<String> apiPrefixes(String roleCode) {
        return API_PREFIXES.getOrDefault(roleCode, List.of());
    }

    public static String pagePrefix(String roleCode) {
        return PAGE_PREFIXES.getOrDefault(roleCode, "");
    }

    public static List<String> menuKeys(String roleCode) {
        return MENU_KEYS.getOrDefault(roleCode, List.of());
    }

    /** 由 /api/xxx 前缀推断所需角色；通用接口返回 null */
    public static String roleOfApiPath(String path) {
        if (path == null) return null;
        for (var entry : API_PREFIXES.entrySet()) {
            for (String prefix : entry.getValue()) {
                if (path.startsWith(prefix)) return entry.getKey();
            }
        }
        return null;
    }

    /** 由页面路径推断所需角色；公共页面返回 null */
    public static String roleOfPagePath(String path) {
        if (path == null) return null;
        for (var entry : PAGE_PREFIXES.entrySet()) {
            if (path.startsWith(entry.getValue())) return entry.getKey();
        }
        return null;
    }

    /** 判断角色是否有权访问该页面路径 */
    public static boolean canAccessPage(String roleCode, String path) {
        if (path == null) return false;
        if ("/common/profile.html".equals(path)) return true;
        String required = roleOfPagePath(path);
        return required == null || required.equals(roleCode);
    }
}
