package com.smartedu.edusmart.student.studentb.dto;

import lombok.Data;

import java.math.BigDecimal;

/** 测试用例（学生可见视图；隐藏用例仅显示名称与分值，不展示输入/期望输出） */
@Data
public class LabTestcaseVO {
    private Long testcaseId;
    private String caseName;
    private BigDecimal score;
    private Boolean isHidden;
    private String inputData;
    private String expectedOutput;
}
