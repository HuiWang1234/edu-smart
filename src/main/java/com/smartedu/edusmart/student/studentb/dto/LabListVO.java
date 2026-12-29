package com.smartedu.edusmart.student.studentb.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** 我的实验列表项（含截止时间与状态） */
@Data
public class LabListVO {
    private Long experimentId;
    private Long courseId;
    private String courseName;
    private String title;
    private String language;
    private OffsetDateTime deadline;
    private BigDecimal maxScore;
    /** 学生在该实验上的最佳状态（无提交为 null） */
    private String lastStatus;
    /** 最佳得分 */
    private BigDecimal bestScore;
    /** 提交次数 */
    private Integer submitCount;
}
