package com.smartedu.edusmart.common.entity;

import lombok.Data;
/**
 * kg_relation（表 kg_relation）
 */
@Data
public class KgRelation {
    private Long relationId;
    private Long courseId;
    private Long sourceKnowledgeId;
    private Long targetKnowledgeId;
    private String relationType;
}
