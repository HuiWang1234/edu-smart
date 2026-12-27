package com.smartedu.edusmart.admin.controller;

import com.smartedu.edusmart.admin.dto.TemplateRequest;
import com.smartedu.edusmart.admin.dto.TemplateUpdateRequest;
import com.smartedu.edusmart.admin.service.AdminTemplateService;
import com.smartedu.edusmart.common.dto.ApiResponse;
import com.smartedu.edusmart.common.dto.PageResult;
import com.smartedu.edusmart.common.entity.SysNotificationTemplate;
import com.smartedu.edusmart.common.util.SessionContext;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** 管理员端消息模板管理 */
@RestController
@RequestMapping("/api/admin/template")
@RequiredArgsConstructor
public class AdminTemplateController {

    private final AdminTemplateService templateService;

    @GetMapping("/list")
    public ApiResponse<PageResult<SysNotificationTemplate>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpSession session) {
        SessionContext.requireAdmin(session);
        return ApiResponse.ok(templateService.list(keyword, page, size));
    }

    @GetMapping("/all")
    public ApiResponse<List<SysNotificationTemplate>> all(HttpSession session) {
        SessionContext.requireAdmin(session);
        return ApiResponse.ok(templateService.all());
    }

    @PostMapping
    public ApiResponse<SysNotificationTemplate> create(@RequestBody TemplateRequest req, HttpSession session) {
        SessionContext.requireAdmin(session);
        return ApiResponse.ok("模板已新增", templateService.create(req));
    }

    @PutMapping("/{templateId}")
    public ApiResponse<SysNotificationTemplate> update(@PathVariable Long templateId,
                                                       @RequestBody TemplateUpdateRequest req,
                                                       HttpSession session) {
        SessionContext.requireAdmin(session);
        return ApiResponse.ok("模板已保存", templateService.update(templateId, req));
    }

    @DeleteMapping("/{templateId}")
    public ApiResponse<Void> delete(@PathVariable Long templateId, HttpSession session) {
        SessionContext.requireAdmin(session);
        templateService.delete(templateId);
        return ApiResponse.ok("模板已删除", null);
    }
}
