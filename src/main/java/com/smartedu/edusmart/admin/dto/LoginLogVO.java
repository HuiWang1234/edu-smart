package com.smartedu.edusmart.admin.dto;

import lombok.Data;

import java.time.OffsetDateTime;

/** 登录记录展示对象（含尝试账号对应的姓名） */
@Data
public class LoginLogVO {
    private Long logId;
    private Long userId;
    private String usernameAttempt;
    private String realName;
    private String loginIp;
    private String loginResult;
    private String failReason;
    private OffsetDateTime loginTime;
}
