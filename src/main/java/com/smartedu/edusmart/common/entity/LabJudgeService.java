package com.smartedu.edusmart.common.entity;

import lombok.Data;
import java.time.OffsetDateTime;

/**
 * lab_judge_service（表 lab_judge_service）
 */
@Data
public class LabJudgeService {
    private Long serviceId;
    private String serviceName;
    private String endpoint;
    private Boolean enabled;
    private OffsetDateTime updatedAt;
}
