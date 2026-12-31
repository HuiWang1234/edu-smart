package com.smartedu.edusmart.student.studentb.dto;

import lombok.Data;

/**
 * 个人中心「我的课程与班级」中的课程条目
 */
@Data
public class CenterCourseVO {
    private Long courseId;
    private String courseCode;
    private String courseName;
    private String teacherName;
    private String status;
}
