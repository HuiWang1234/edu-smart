package com.smartedu.edusmart.common.entity;

import lombok.Data;

import java.time.OffsetDateTime;

/**
 * 用户表 sys_user；roleCode / roleName 为联表查询出的角色信息
 */
@Data
public class SysUser {
    private Long userId;
    private String username;
    private String passwordHash;
    private String realName;
    private Long roleId;
    private String studentNo;
    private String gender;
    private String phone;
    private String email;
    private String avatarUrl;
    private String grade;
    private String major;
    private String status;
    private String auditStatus;
    private String auditRemark;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    private String roleCode;
    private String roleName;
}
