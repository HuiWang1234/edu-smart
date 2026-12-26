package com.smartedu.edusmart.common.entity;

import lombok.Data;
import java.time.LocalDate;
import java.time.OffsetDateTime;

/**
 * 班级表；学生人数由 edu_class_student 统计（表 edu_class）
 */
@Data
public class EduClass {
    private Long classId;
    private String className;
    private String grade;
    private String major;
    private Long headTeacherId;
    private LocalDate foundedAt;
    private OffsetDateTime createdAt;
}
