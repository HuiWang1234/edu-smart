package com.smartedu.edusmart.admin.dto;

import lombok.Data;

import java.util.List;

/** 班级详情：基本信息 + 学生名单 + 关联课程 */
@Data
public class ClassDetailVO {
    private ClassVO basic;
    private List<ClassStudentVO> students;
    private List<ClassCourseVO> courses;
}
