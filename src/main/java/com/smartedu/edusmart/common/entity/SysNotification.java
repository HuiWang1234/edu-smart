package com.smartedu.edusmart.common.entity;

import lombok.Data;
import java.time.OffsetDateTime;

/**
 * 站内通知主表，兼作通知发送记录；催交提醒也写入本表（表 sys_notification）
 */
@Data
public class SysNotification {
    private Long notificationId;
    private Long templateId;
    private Long senderId;
    private String title;
    private String content;
    private String targetRole;
    private Long targetUserId;
    private String bizType;
    private Long bizId;
    private String jumpUrl;
    private OffsetDateTime publishTime;
}
