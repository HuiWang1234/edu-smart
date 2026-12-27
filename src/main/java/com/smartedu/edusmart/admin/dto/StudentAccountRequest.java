package com.smartedu.edusmart.admin.dto;

/** 新增/编辑学生账号；编辑时 classId 为 null 表示移出班级，password 忽略 */
public record StudentAccountRequest(
        String username,
        String realName,
        String studentNo,
        String gender,
        String phone,
        String email,
        String grade,
        String major,
        Long classId,
        String password
) {
}
