package com.smartedu.edusmart.admin.dto;

import java.time.LocalDate;

/** 创建班级：年级/专业选择、班级名称、关联教师账号 */
public record ClassCreateRequest(
        String className,
        String grade,
        String major,
        Long headTeacherId,
        LocalDate foundedAt
) {
}
