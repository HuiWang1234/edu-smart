package com.smartedu.edusmart.admin.dto;

import lombok.Data;

import java.util.List;

/** 按「年级 + 专业」分组后的班级列表 */
@Data
public class ClassGroupVO {
    private String grade;
    private String major;
    private long studentCount;
    private List<ClassVO> classes;
}
