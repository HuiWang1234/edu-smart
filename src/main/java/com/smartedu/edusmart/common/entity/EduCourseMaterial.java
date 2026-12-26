package com.smartedu.edusmart.common.entity;

import lombok.Data;
import java.time.OffsetDateTime;

/**
 * edu_course_material（表 edu_course_material）
 */
@Data
public class EduCourseMaterial {
    private Long materialId;
    private Long courseId;
    private String title;
    private String fileUrl;
    private String fileName;
    private Long uploadedBy;
    private OffsetDateTime createdAt;
}
