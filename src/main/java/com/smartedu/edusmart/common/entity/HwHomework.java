package com.smartedu.edusmart.common.entity;

import lombok.Data;
import java.time.OffsetDateTime;

/**
 * 作业表；未开始/进行中/已截止由 start_time 与 deadline 判断，得分固定 0~100（表 hw_homework）
 */
@Data
public class HwHomework {
    private Long homeworkId;
    private Long courseId;
    private Long classId;
    private Long teacherId;
    private String title;
    private String requirement;
    private String attachmentUrl;
    private String attachmentName;
    private OffsetDateTime startTime;
    private OffsetDateTime deadline;
    private Boolean allowResubmit;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
