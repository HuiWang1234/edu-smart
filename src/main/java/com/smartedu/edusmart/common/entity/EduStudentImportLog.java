package com.smartedu.edusmart.common.entity;

import lombok.Data;
import java.time.OffsetDateTime;

/**
 * 批量导入学生账号的逐行结果；成功/失败数按 batch_no 统计（表 edu_student_import_log）
 */
@Data
public class EduStudentImportLog {
    private Long logId;
    private String batchNo;
    private Long courseId;
    private Long classId;
    private Integer rowNo;
    private String studentNo;
    private String realName;
    private String result;
    private String failReason;
    private OffsetDateTime createdAt;
}
