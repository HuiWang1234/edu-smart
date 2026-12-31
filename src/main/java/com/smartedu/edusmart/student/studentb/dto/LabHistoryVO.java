package com.smartedu.edusmart.student.studentb.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** 历史提交记录列表项 */
@Data
public class LabHistoryVO {
    private Long submissionId;
    private Long experimentId;
    private String status;
    private BigDecimal score;
    private Integer passedCount;
    private Integer totalCount;
    private OffsetDateTime submitTime;
}
