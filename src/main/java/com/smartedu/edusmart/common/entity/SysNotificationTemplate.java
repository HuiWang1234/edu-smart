package com.smartedu.edusmart.common.entity;

import lombok.Data;
/**
 * sys_notification_template（表 sys_notification_template）
 */
@Data
public class SysNotificationTemplate {
    private Long templateId;
    private String templateCode;
    private String templateName;
    private String titleTemplate;
    private String contentTemplate;
}
