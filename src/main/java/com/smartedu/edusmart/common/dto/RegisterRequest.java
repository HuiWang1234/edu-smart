package com.smartedu.edusmart.common.dto;

public record RegisterRequest(
        String username,
        String password,
        String realName,
        String roleCode,
        String studentNo,
        String gender,
        String phone,
        String email,
        String grade,
        String major
) {
}
