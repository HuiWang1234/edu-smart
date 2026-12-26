package com.smartedu.edusmart.common.entity;

import lombok.Data;
/**
 * sys_user_notification_setting（表 sys_user_notification_setting）
 */
@Data
public class SysUserNotificationSetting {
    private Long userId;
    private Boolean homeworkRemind;
    private Boolean examRemind;
    private Boolean labRemind;
    private Boolean gradeRemind;
}
