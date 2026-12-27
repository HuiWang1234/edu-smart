package com.smartedu.edusmart.common.dto;

/** 发布站内通知（按角色群发或指定单个用户，二选一） */
public record NotificationPublishRequest(
        Long templateId,
        String title,
        String content,
        String targetRole,
        Long targetUserId,
        String jumpUrl
) {
}
