package com.smartedu.edusmart.common.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * exam_submission（表 exam_submission）
 */
@Data
public class ExamSubmission {
    private Long submissionId;
    private Long examId;
    private Long studentId;
    private OffsetDateTime startTime;
    private OffsetDateTime submitTime;
    private Boolean autoSubmitted;
    private String status;
    private BigDecimal totalScore;
    private BigDecimal objectiveScore;
}
