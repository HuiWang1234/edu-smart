package com.smartedu.edusmart.admin.dto;

import lombok.Data;

/** 班级关联课程视图 */
@Data
public class ClassCourseVO {
    private Long courseId;
    private String courseCode;
    private String courseName;
    private Long teacherId;
    private String teacherName;
    private String status;
}
