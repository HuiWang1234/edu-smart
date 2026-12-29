package com.smartedu.edusmart.student.studentb.dto;

import lombok.Data;

/** 知识点（列表/节点用） */
@Data
public class KgKnowledgeVO {
    private Long knowledgeId;
    private Long courseId;
    private Long chapterId;
    private String chapterName;
    private String name;
    private String description;
    private String difficulty;
    private Integer sortOrder;
}
