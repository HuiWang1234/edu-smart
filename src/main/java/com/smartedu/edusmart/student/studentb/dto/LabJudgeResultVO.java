package com.smartedu.edusmart.student.studentb.dto;

import lombok.Data;

import java.math.BigDecimal;

/** 单个测试用例的判题结果 */
@Data
public class LabJudgeResultVO {
    private Long testcaseId;
    private String caseName;
    private Boolean passed;
    private String actualOutput;
    private Integer runtimeMs;
    private String errorMessage;
    private BigDecimal score;
    private Boolean isHidden;
}
