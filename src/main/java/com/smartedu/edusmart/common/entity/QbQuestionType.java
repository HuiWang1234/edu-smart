package com.smartedu.edusmart.common.entity;

import lombok.Data;
/**
 * qb_question_type（表 qb_question_type）
 */
@Data
public class QbQuestionType {
    private Long typeId;
    private Long courseId;
    private String typeCode;
    private String typeName;
    private Integer sortOrder;
}
