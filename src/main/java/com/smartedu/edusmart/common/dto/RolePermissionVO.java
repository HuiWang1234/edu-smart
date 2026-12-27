package com.smartedu.edusmart.common.dto;

import java.util.List;

/**
 * 当前角色的权限视图：供 /api/auth/permissions 与前端/管理端展示
 */
public record RolePermissionVO(
        String roleCode,
        String roleName,
        String homePath,
        String pagePrefix,
        List<String> apiPrefixes,
        List<String> menuKeys
) {
}
