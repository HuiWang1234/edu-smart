package com.smartedu.edusmart.student.studentb.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

/** 实验详情（含代码模板、测试用例概况） */
@Data
public class LabDetailVO {
    private Long experimentId;
    private Long courseId;
    private String courseName;
    private String title;
    private String description;
    private String codeTemplate;
    private String language;
    private Integer timeLimitMs;
    private Integer memoryLimitMb;
    private OffsetDateTime deadline;
    private BigDecimal maxScore;
    /** 测试用例数（学生可见，隐藏用例只显示数量） */
    private Integer testcaseCount;
    /** 可见测试用例（非隐藏），隐藏用例不返回输入输出 */
    private List<LabTestcaseVO> testcases;
}
