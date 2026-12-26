package com.smartedu.edusmart.common.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * 题库题目；批量导入/导出/批量删除/批量改难度直接操作本表，无需操作日志表（表 qb_question）
 */
@Data
public class QbQuestion {
    private Long questionId;
    private Long courseId;
    private Long typeId;
    private Long teacherId;
    private String stem;
    private String optionsJson;
    private String answer;
    private String analysis;
    private String difficulty;
    private BigDecimal defaultScore;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
