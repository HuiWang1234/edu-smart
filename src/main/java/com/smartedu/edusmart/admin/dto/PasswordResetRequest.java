package com.smartedu.edusmart.admin.dto;

/** 管理员重置用户密码请求 */
public record PasswordResetRequest(Long userId, String newPassword) {
}
