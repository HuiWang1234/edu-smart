package com.smartedu.edusmart.common.entity;

import lombok.Data;
import java.math.BigDecimal;

/**
 * lab_testcase（表 lab_testcase）
 */
@Data
public class LabTestcase {
    private Long testcaseId;
    private Long experimentId;
    private String caseName;
    private String inputData;
    private String expectedOutput;
    private BigDecimal score;
    private Boolean isHidden;
    private Integer sortOrder;
}
