package com.smartedu.edusmart.common.dto;

import java.time.OffsetDateTime;

/**
 * 返回给前端的用户信息（不含密码哈希）
 */
public record UserVO(
        Long userId,
        String username,
        String realName,
        String roleCode,
        String roleName,
        String studentNo,
        String gender,
        String phone,
        String email,
        String avatarUrl,
        String grade,
        String major,
        String status,
        String auditStatus,
        String auditRemark,
        OffsetDateTime createdAt,
        String homePath
) {
    public static String homePathOf(String roleCode) {
        if (roleCode == null) {
            return "/login.html";
        }
        return switch (roleCode) {
            case "ADMIN" -> "/admin/home.html";
            case "TEACHER" -> "/teacher/teacherb/home.html";
            case "STUDENT" -> "/student/home.html";
            default -> "/login.html";
        };
    }
}
