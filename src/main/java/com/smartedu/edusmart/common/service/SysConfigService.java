package com.smartedu.edusmart.common.service;

import com.smartedu.edusmart.common.entity.SysSystemConfig;
import com.smartedu.edusmart.common.mapper.SysSystemConfigMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统参数读取服务：供各业务模块按 config_key 读取配置，修改后立即生效
 */
@Service
@RequiredArgsConstructor
public class SysConfigService {

    private final SysSystemConfigMapper configMapper;

    public String get(String key) {
        SysSystemConfig config = configMapper.findByKey(key);
        return config == null ? null : config.getConfigValue();
    }

    public String getOrDefault(String key, String defaultValue) {
        String value = get(key);
        return value == null || value.isBlank() ? defaultValue : value.trim();
    }

    public int getInt(String key, int defaultValue) {
        try {
            return Integer.parseInt(getOrDefault(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        String value = get(key);
        if (value == null || value.isBlank()) return defaultValue;
        return Boolean.parseBoolean(value.trim());
    }

    public Map<String, String> getAllAsMap() {
        Map<String, String> result = new LinkedHashMap<>();
        List<SysSystemConfig> list = configMapper.listAll();
        if (list != null) {
            for (SysSystemConfig c : list) {
                result.put(c.getConfigKey(), c.getConfigValue());
            }
        }
        return result;
    }
}
