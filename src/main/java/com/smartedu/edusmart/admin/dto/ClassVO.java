package com.smartedu.edusmart.admin.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.OffsetDateTime;

/** 班级列表视图：含班主任姓名与实时学生人数 */
@Data
public class ClassVO {
    private Long classId;
    private String className;
    private String grade;
    private String major;
    private Long headTeacherId;
    private String headTeacherName;
    private String headTeacherUsername;
    private long studentCount;
    private LocalDate foundedAt;
    private OffsetDateTime createdAt;
}
