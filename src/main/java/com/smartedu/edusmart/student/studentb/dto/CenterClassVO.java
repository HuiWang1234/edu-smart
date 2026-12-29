package com.smartedu.edusmart.student.studentb.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/**
 * 个人中心「我的课程与班级」：一条班级及其关联课程
 */
@Data
public class CenterClassVO {
    private Long classId;
    private String className;
    private String grade;
    private String major;
    private String headTeacherName;
    private LocalDate foundedAt;
    private List<CenterCourseVO> courses;
}
