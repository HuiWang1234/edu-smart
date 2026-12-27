package com.smartedu.edusmart.admin.dto;

import lombok.Data;

import java.util.List;

/** 创建班级与筛选表单的选项数据 */
@Data
public class ClassOptionsVO {
    private List<String> grades;
    private List<String> majors;
    private List<TeacherOption> teachers;

    @Data
    public static class TeacherOption {
        private Long userId;
        private String username;
        private String realName;
    }
}
