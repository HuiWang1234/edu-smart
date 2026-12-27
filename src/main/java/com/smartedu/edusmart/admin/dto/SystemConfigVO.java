package com.smartedu.edusmart.admin.dto;

/** 系统参数视图：builtIn 标记初始化脚本内置的关键参数 */
public record SystemConfigVO(
        Long configId,
        String configKey,
        String configValue,
        String configDesc,
        boolean builtIn
) {
}
