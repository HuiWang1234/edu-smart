package com.smartedu.edusmart.student.studentb.dto;

import lombok.Data;

/** 与某知识点相关联的另一知识点及关系类型 */
@Data
public class KgRelatedKnowledgeVO {
    private Long knowledgeId;
    private String name;
    private String relationType;
    /** 方向：OUT 表示当前知识点是源，IN 表示当前知识点是目标 */
    private String direction;
}
