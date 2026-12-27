package com.smartedu.edusmart.admin.service;

import com.smartedu.edusmart.admin.dto.SystemConfigRequest;
import com.smartedu.edusmart.admin.dto.SystemConfigUpdateRequest;
import com.smartedu.edusmart.admin.dto.SystemConfigVO;
import com.smartedu.edusmart.admin.mapper.AdminConfigMapper;
import com.smartedu.edusmart.common.dto.PageResult;
import com.smartedu.edusmart.common.entity.SysSystemConfig;
import com.smartedu.edusmart.common.exception.BizException;
import com.smartedu.edusmart.common.mapper.SysSystemConfigMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 系统参数管理：列表查询、新增、修改参数值、内置参数删除保护
 */
@Service
@RequiredArgsConstructor
public class AdminConfigService {

    /** 与 eduhub_init.sql 8.3 初始化参数保持一致；内置参数仅可改值，不可删除 */
    public static final Set<String> BUILT_IN_KEYS = Set.of(
            "default_user_password", "max_upload_size_mb", "allowed_file_ext",
            "homework_resubmit", "exam_auto_submit", "ai_assistant_enabled", "judge_endpoint"
    );

    private final AdminConfigMapper configMapper;
    private final SysSystemConfigMapper baseMapper;

    public PageResult<SystemConfigVO> list(String keyword, int page, int size) {
        int p = Math.max(page, 1);
        int s = Math.min(Math.max(size, 1), 100);
        String kw = trimToNull(keyword);
        long total = configMapper.count(kw);
        List<SystemConfigVO> items = configMapper.list(kw, (p - 1) * s, s).stream()
                .map(this::toVO)
                .toList();
        return PageResult.of(items, total, p, s);
    }

    public Map<String, Object> stats() {
        List<SysSystemConfig> all = baseMapper.listAll();
        int builtIn = 0;
        if (all != null) {
            for (SysSystemConfig c : all) {
                if (BUILT_IN_KEYS.contains(c.getConfigKey())) builtIn++;
            }
        }
        int total = all == null ? 0 : all.size();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("total", total);
        result.put("builtIn", builtIn);
        result.put("custom", total - builtIn);
        return result;
    }

    public SystemConfigVO create(SystemConfigRequest req) {
        if (req == null) throw new BizException(400, "请求参数不能为空");
        String key = clean(req.configKey());
        String value = clean(req.configValue());
        String desc = clean(req.configDesc());
        if (!key.matches("^[A-Za-z][A-Za-z0-9_]{1,99}$")) {
            throw new BizException(400, "参数键须以字母开头，由 2~100 位字母、数字或下划线组成");
        }
        if (value.isEmpty() || value.length() > 4000) {
            throw new BizException(400, "参数值不能为空且不超过 4000 个字符");
        }
        if (desc.length() > 255) {
            throw new BizException(400, "参数说明不超过 255 个字符");
        }
        if (configMapper.findByKey(key) != null) {
            throw new BizException(400, "参数键已存在：" + key);
        }
        SysSystemConfig entity = new SysSystemConfig();
        entity.setConfigKey(key);
        entity.setConfigValue(value);
        entity.setConfigDesc(desc.isEmpty() ? null : desc);
        configMapper.insert(entity);
        return toVO(entity);
    }

    public SystemConfigVO update(Long configId, SystemConfigUpdateRequest req) {
        if (configId == null || req == null) throw new BizException(400, "缺少参数 ID 或请求体");
        SysSystemConfig entity = baseMapper.findById(configId);
        if (entity == null) throw new BizException(404, "系统参数不存在");
        String value = clean(req.configValue());
        String desc = clean(req.configDesc());
        if (value.isEmpty() || value.length() > 4000) {
            throw new BizException(400, "参数值不能为空且不超过 4000 个字符");
        }
        if (desc.length() > 255) {
            throw new BizException(400, "参数说明不超过 255 个字符");
        }
        entity.setConfigValue(value);
        entity.setConfigDesc(desc.isEmpty() ? null : desc);
        configMapper.update(entity);
        return toVO(entity);
    }

    public void delete(Long configId) {
        if (configId == null) throw new BizException(400, "缺少参数 ID");
        SysSystemConfig entity = baseMapper.findById(configId);
        if (entity == null) throw new BizException(404, "系统参数不存在");
        if (BUILT_IN_KEYS.contains(entity.getConfigKey())) {
            throw new BizException(400, "内置系统参数不允许删除，可修改参数值");
        }
        configMapper.deleteById(configId);
    }

    private SystemConfigVO toVO(SysSystemConfig c) {
        return new SystemConfigVO(c.getConfigId(), c.getConfigKey(), c.getConfigValue(),
                c.getConfigDesc(), BUILT_IN_KEYS.contains(c.getConfigKey()));
    }

    private static String clean(String s) {
        return s == null ? "" : s.trim();
    }

    private static String trimToNull(String s) {
        String t = clean(s);
        return t.isEmpty() ? null : t;
    }
}
