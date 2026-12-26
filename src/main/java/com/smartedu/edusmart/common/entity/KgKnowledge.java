package com.smartedu.edusmart.common.entity;

import lombok.Data;
/**
 * kg_knowledge（表 kg_knowledge）
 */
@Data
public class KgKnowledge {
    private Long knowledgeId;
    private Long courseId;
    private Long chapterId;
    private String name;
    private String description;
    private String difficulty;
    private Integer sortOrder;
}
