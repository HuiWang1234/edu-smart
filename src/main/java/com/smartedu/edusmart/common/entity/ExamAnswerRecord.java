package com.smartedu.edusmart.common.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * exam_answer_record（表 exam_answer_record）
 */
@Data
public class ExamAnswerRecord {
    private Long answerId;
    private Long submissionId;
    private Long questionId;
    private String studentAnswer;
    private Boolean isCorrect;
    private BigDecimal score;
    private OffsetDateTime updatedAt;
}
