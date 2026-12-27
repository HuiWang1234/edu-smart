package com.smartedu.edusmart.admin.dto;

import lombok.Data;

/** 班级学生名单视图 */
@Data
public class ClassStudentVO {
    private Long userId;
    private String username;
    private String studentNo;
    private String realName;
    private String gender;
    private String phone;
    private String email;
    private String grade;
    private String major;
    private String status;
    private String auditStatus;
}
