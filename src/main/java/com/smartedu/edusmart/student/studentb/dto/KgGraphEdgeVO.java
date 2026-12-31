package com.smartedu.edusmart.student.studentb.dto;

import lombok.Data;

/** 图谱边（知识点间关系） */
@Data
public class KgGraphEdgeVO {
    private Long sourceKnowledgeId;
    private Long targetKnowledgeId;
    private String relationType;
}
