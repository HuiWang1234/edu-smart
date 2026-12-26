package com.smartedu.edusmart.common.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * 作业提交与批改；截止前重交更新同一行并累加 submit_count（表 hw_submission）
 */
@Data
public class HwSubmission {
    private Long submissionId;
    private Long homeworkId;
    private Long studentId;
    private String contentText;
    private String fileUrl;
    private String fileName;
    private Integer submitCount;
    private OffsetDateTime submitTime;
    private String status;
    private BigDecimal score;
    private String comment;
    private Long gradedBy;
    private OffsetDateTime gradedAt;
}
