package com.smartedu.edusmart.common.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * 考试表；未开始/进行中/已结束由 start_time 与 end_time 判断（表 exam_exam）
 */
@Data
public class ExamExam {
    private Long examId;
    private Long courseId;
    private Long teacherId;
    private String name;
    private Integer durationMinutes;
    private OffsetDateTime startTime;
    private OffsetDateTime endTime;
    private BigDecimal totalScore;
    private Boolean autoSubmit;
    private Boolean allowTempSave;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
