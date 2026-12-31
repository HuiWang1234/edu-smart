package com.smartedu.edusmart.admin.dto;

/** 手动添加学生：以学号关联 sys_user 账号 */
public record ClassStudentAddRequest(
        String studentNo
) {
}
