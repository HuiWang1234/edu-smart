package com.smartedu.edusmart.common.dto;

import lombok.Data;

import java.time.OffsetDateTime;

/** 单条通知的收件人与阅读状态明细 */
@Data
public class RecipientVO {
    private Long id;
    private Long userId;
    private String username;
    private String realName;
    private String roleName;
    private Boolean isRead;
    private OffsetDateTime readAt;
}
