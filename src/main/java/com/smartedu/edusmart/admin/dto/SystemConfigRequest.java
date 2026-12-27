package com.smartedu.edusmart.admin.dto;

/** 新增系统参数 */
public record SystemConfigRequest(
        String configKey,
        String configValue,
        String configDesc
) {
}
