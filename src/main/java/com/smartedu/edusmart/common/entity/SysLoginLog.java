package com.smartedu.edusmart.common.entity;

import lombok.Data;

import java.time.OffsetDateTime;

/**
 * 登录记录表 sys_login_log
 */
@Data
public class SysLoginLog {
    private Long logId;
    private Long userId;
    private String usernameAttempt;
    private String loginIp;
    private String loginResult;
    private String failReason;
    private OffsetDateTime loginTime;
}
