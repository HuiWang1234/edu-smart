package com.smartedu.edusmart.admin.dto;

/** 修改消息模板（模板编码创建后不可修改） */
public record TemplateUpdateRequest(
        String templateName,
        String titleTemplate,
        String contentTemplate
) {
}
