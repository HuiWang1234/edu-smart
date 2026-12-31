package com.smartedu.edusmart.common.dto;

import lombok.Data;

import java.time.OffsetDateTime;

/** 用户收件箱中的一条通知 */
@Data
public class NotificationVO {
    private Long id;
    private Long notificationId;
    private Long userId;
    private Boolean isRead;
    private OffsetDateTime readAt;
    private String title;
    private String content;
    private String targetRole;
    private String bizType;
    private Long bizId;
    private String jumpUrl;
    private OffsetDateTime publishTime;
    private String senderName;
}
