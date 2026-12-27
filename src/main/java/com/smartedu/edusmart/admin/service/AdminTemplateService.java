package com.smartedu.edusmart.admin.service;

import com.smartedu.edusmart.admin.dto.TemplateRequest;
import com.smartedu.edusmart.admin.dto.TemplateUpdateRequest;
import com.smartedu.edusmart.common.dto.PageResult;
import com.smartedu.edusmart.common.entity.SysNotificationTemplate;
import com.smartedu.edusmart.common.exception.BizException;
import com.smartedu.edusmart.common.mapper.SysNotificationTemplateMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/** 管理员端消息模板维护 */
@Service
@RequiredArgsConstructor
public class AdminTemplateService {

    private final SysNotificationTemplateMapper templateMapper;

    public PageResult<SysNotificationTemplate> list(String keyword, int page, int size) {
        int p = Math.max(page, 1);
        int s = Math.min(Math.max(size, 1), 100);
        String kw = trimToNull(keyword);
        long total = templateMapper.countSearch(kw);
        List<SysNotificationTemplate> items = templateMapper.search(kw, (p - 1) * s, s);
        return PageResult.of(items, total, p, s);
    }

    public List<SysNotificationTemplate> all() {
        return templateMapper.search(null, 0, 1000);
    }

    public SysNotificationTemplate create(TemplateRequest req) {
        if (req == null) throw new BizException(400, "请求参数不能为空");
        String code = clean(req.templateCode()).toUpperCase();
        if (!code.matches("^[A-Z][A-Z0-9_]{1,63}$")) {
            throw new BizException(400, "模板编码须以大写字母开头，由 2~64 位大写字母、数字或下划线组成");
        }
        if (templateMapper.findByCode(code) != null) {
            throw new BizException(400, "模板编码已存在：" + code);
        }
        SysNotificationTemplate entity = new SysNotificationTemplate();
        entity.setTemplateCode(code);
        fillContent(entity, req.templateName(), req.titleTemplate(), req.contentTemplate());
        templateMapper.insert(entity);
        return entity;
    }

    public SysNotificationTemplate update(Long templateId, TemplateUpdateRequest req) {
        if (templateId == null || req == null) throw new BizException(400, "缺少模板 ID 或请求体");
        SysNotificationTemplate entity = templateMapper.findById(templateId);
        if (entity == null) throw new BizException(404, "消息模板不存在");
        fillContent(entity, req.templateName(), req.titleTemplate(), req.contentTemplate());
        templateMapper.update(entity);
        return entity;
    }

    public void delete(Long templateId) {
        if (templateId == null) throw new BizException(400, "缺少模板 ID");
        if (templateMapper.findById(templateId) == null) throw new BizException(404, "消息模板不存在");
        // sys_notification.template_id 为 ON DELETE SET NULL，不影响历史发送记录
        templateMapper.deleteById(templateId);
    }

    private static void fillContent(SysNotificationTemplate entity,
                                    String name, String title, String content) {
        String n = clean(name);
        String t = clean(title);
        String c = clean(content);
        if (n.isEmpty() || n.length() > 100) {
            throw new BizException(400, "模板名称不能为空且不超过 100 个字符");
        }
        if (t.isEmpty() || t.length() > 255) {
            throw new BizException(400, "标题模板不能为空且不超过 255 个字符");
        }
        if (c.isEmpty() || c.length() > 4000) {
            throw new BizException(400, "内容模板不能为空且不超过 4000 个字符");
        }
        entity.setTemplateName(n);
        entity.setTitleTemplate(t);
        entity.setContentTemplate(c);
    }

    private static String clean(String s) {
        return s == null ? "" : s.trim();
    }

    private static String trimToNull(String s) {
        String t = clean(s);
        return t.isEmpty() ? null : t;
    }
}
