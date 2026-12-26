package com.smartedu.edusmart.common.entity;

import lombok.Data;
import java.time.OffsetDateTime;

/**
 * 课程表；删除采用物理删除，相关关联由外键级联处理（表 edu_course）
 */
@Data
public class EduCourse {
    private Long courseId;
    private String courseCode;
    private String courseName;
    private Long teacherId;
    private String outline;
    private String descriptionHtml;
    private String coverUrl;
    private String status;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
