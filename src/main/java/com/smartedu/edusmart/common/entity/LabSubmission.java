package com.smartedu.edusmart.common.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * lab_submission（表 lab_submission）
 */
@Data
public class LabSubmission {
    private Long submissionId;
    private Long experimentId;
    private Long studentId;
    private String codeText;
    private String language;
    private String status;
    private String compileOutput;
    private BigDecimal score;
    private Integer passedCount;
    private Integer totalCount;
    private Integer judgeDurationMs;
    private String errorMessage;
    private OffsetDateTime submitTime;
}
