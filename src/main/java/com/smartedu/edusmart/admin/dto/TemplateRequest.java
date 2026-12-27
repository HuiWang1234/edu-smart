package com.smartedu.edusmart.admin.dto;

/** 新增消息模板 */
public record TemplateRequest(
        String templateCode,
        String templateName,
        String titleTemplate,
        String contentTemplate
) {
}
