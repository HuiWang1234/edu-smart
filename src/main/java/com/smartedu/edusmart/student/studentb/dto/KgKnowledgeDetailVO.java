package com.smartedu.edusmart.student.studentb.dto;

import lombok.Data;

import java.util.List;

/** 知识点详情（含关联知识点） */
@Data
public class KgKnowledgeDetailVO {
    private Long knowledgeId;
    private Long courseId;
    private String courseName;
    private Long chapterId;
    private String chapterName;
    private String name;
    private String description;
    private String difficulty;
    private Integer sortOrder;
    /** 关联知识点（经 kg_relation 相连，含关系类型） */
    private List<KgRelatedKnowledgeVO> related;
}
