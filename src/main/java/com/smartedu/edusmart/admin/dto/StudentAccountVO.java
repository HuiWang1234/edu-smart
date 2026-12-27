package com.smartedu.edusmart.admin.dto;

import lombok.Data;

import java.time.OffsetDateTime;

/** 学生账号维护列表视图（含所在班级） */
@Data
public class StudentAccountVO {
    private Long userId;
    private String username;
    private String realName;
    private String studentNo;
    private String gender;
    private String phone;
    private String email;
    private String grade;
    private String major;
    private Long classId;
    private String className;
    private String status;
    private String auditStatus;
    private OffsetDateTime createdAt;
}
