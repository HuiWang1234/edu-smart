package com.smartedu.edusmart.student.studentb.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

/** 一次提交的完整评测结果（提交执行结果页） */
@Data
public class LabSubmissionVO {
    private Long submissionId;
    private Long experimentId;
    private String experimentTitle;
    private String status;
    private String compileOutput;
    private BigDecimal score;
    private Integer passedCount;
    private Integer totalCount;
    private Integer judgeDurationMs;
    private String errorMessage;
    private OffsetDateTime submitTime;
    private List<LabJudgeResultVO> results;
}
