package com.smartedu.edusmart.admin.dto;

/** 账号启用 / 停用请求 */
public record AccountStatusRequest(Long userId, String status) {
}
