package com.smartedu.edusmart.student.studentb.dto;

import lombok.Data;

/** 课程图谱列表项（我的课程，含图谱规模统计） */
@Data
public class KgCourseVO {
    private Long courseId;
    private String courseCode;
    private String courseName;
    private String teacherName;
    private Integer chapterCount;
    private Integer knowledgeCount;
}
