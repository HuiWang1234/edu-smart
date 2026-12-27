package com.smartedu.edusmart.admin.dto;

/** 修改系统参数值（参数键创建后不可修改） */
public record SystemConfigUpdateRequest(
        String configValue,
        String configDesc
) {
}
