package com.smartedu.edusmart.student.studentb.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 个人中心「通知设置」保存请求：四项提醒开关
 */
@Data
public class NotificationSettingRequest {
    @NotNull(message = "作业提醒开关不能为空")
    private Boolean homeworkRemind;
    @NotNull(message = "考试提醒开关不能为空")
    private Boolean examRemind;
    @NotNull(message = "实验提醒开关不能为空")
    private Boolean labRemind;
    @NotNull(message = "成绩提醒开关不能为空")
    private Boolean gradeRemind;
}
