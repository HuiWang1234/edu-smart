package com.smartedu.edusmart.common.entity;

import lombok.Data;
import java.math.BigDecimal;

/**
 * lab_judge_result（表 lab_judge_result）
 */
@Data
public class LabJudgeResult {
    private Long resultId;
    private Long submissionId;
    private Long testcaseId;
    private String caseName;
    private Boolean passed;
    private String actualOutput;
    private Integer runtimeMs;
    private String errorMessage;
    private BigDecimal score;
}
