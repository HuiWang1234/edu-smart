package com.smartedu.edusmart.common.entity;

import lombok.Data;
import java.time.OffsetDateTime;

/**
 * sys_user_notification（表 sys_user_notification）
 */
@Data
public class SysUserNotification {
    private Long id;
    private Long notificationId;
    private Long userId;
    private Boolean isRead;
    private OffsetDateTime readAt;
}
