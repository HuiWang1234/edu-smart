package com.smartedu.edusmart.student.studentb.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * 个人中心「我的成绩与实验记录」：一条成绩明细
 * category 取值：HOMEWORK / EXAM / LAB
 */
@Data
public class CenterGradeVO {
    /** HOMEWORK / EXAM / LAB */
    private String category;
    /** 作业/考试/实验主键 id（homework_id / exam_id / experiment_id） */
    private Long bizId;
    private String title;
    private String courseName;
    private String status;
    private BigDecimal score;
    /** 满分；实验为 max_score，作业固定 100，考试为 total_score */
    private BigDecimal fullScore;
    /** 实验通过用例数（仅实验有值） */
    private Integer passedCount;
    /** 实验总用例数（仅实验有值） */
    private Integer totalCount;
    private String comment;
    private OffsetDateTime submitTime;
    private OffsetDateTime gradedAt;
}
