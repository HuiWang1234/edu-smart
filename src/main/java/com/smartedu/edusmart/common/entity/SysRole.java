package com.smartedu.edusmart.common.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 角色表 sys_role
 */
@Data
public class SysRole {
    private Long roleId;
    private String roleCode;
    private String roleName;
}
