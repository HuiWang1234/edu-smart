package com.smartedu.edusmart.common.entity;

import lombok.Data;
/**
 * sys_system_config（表 sys_system_config）
 */
@Data
public class SysSystemConfig {
    private Long configId;
    private String configKey;
    private String configValue;
    private String configDesc;
}
