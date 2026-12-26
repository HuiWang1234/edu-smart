package com.smartedu.edusmart.common.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * 实验表；开始时间即创建时间，截止时间用于状态判断（表 lab_experiment）
 */
@Data
public class LabExperiment {
    private Long experimentId;
    private Long courseId;
    private Long teacherId;
    private String title;
    private String description;
    private String codeTemplate;
    private String language;
    private Integer timeLimitMs;
    private Integer memoryLimitMb;
    private OffsetDateTime deadline;
    private BigDecimal maxScore;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
