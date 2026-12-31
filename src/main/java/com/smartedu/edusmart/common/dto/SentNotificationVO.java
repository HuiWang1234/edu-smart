package com.smartedu.edusmart.common.dto;

import lombok.Data;

import java.time.OffsetDateTime;

/** 发送记录（一条通知 + 送达/已读统计） */
@Data
public class SentNotificationVO {
    private Long notificationId;
    private Long templateId;
    private Long senderId;
    private String senderName;
    private String title;
    private String content;
    private String targetRole;
    private Long targetUserId;
    private String targetUserName;
    private String bizType;
    private Long bizId;
    private String jumpUrl;
    private OffsetDateTime publishTime;
    private long deliveredCount;
    private long readCount;

    public long getUnreadCount() {
        return Math.max(0, deliveredCount - readCount);
    }
}
