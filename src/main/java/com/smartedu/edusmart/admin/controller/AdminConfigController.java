package com.smartedu.edusmart.admin.controller;

import com.smartedu.edusmart.admin.dto.SystemConfigRequest;
import com.smartedu.edusmart.admin.dto.SystemConfigUpdateRequest;
import com.smartedu.edusmart.admin.dto.SystemConfigVO;
import com.smartedu.edusmart.admin.service.AdminConfigService;
import com.smartedu.edusmart.common.dto.ApiResponse;
import com.smartedu.edusmart.common.dto.PageResult;
import com.smartedu.edusmart.common.dto.UserVO;
import com.smartedu.edusmart.common.util.SessionContext;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** 管理员端系统参数管理 */
@RestController
@RequestMapping("/api/admin/config")
@RequiredArgsConstructor
public class AdminConfigController {

    private final AdminConfigService configService;

    @GetMapping("/list")
    public ApiResponse<PageResult<SystemConfigVO>> list(@RequestParam(required = false) String keyword,
                                                        @RequestParam(defaultValue = "1") int page,
                                                        @RequestParam(defaultValue = "20") int size,
                                                        HttpSession session) {
        SessionContext.requireAdmin(session);
        return ApiResponse.ok(configService.list(keyword, page, size));
    }

    @GetMapping("/stats")
    public ApiResponse<Map<String, Object>> stats(HttpSession session) {
        SessionContext.requireAdmin(session);
        return ApiResponse.ok(configService.stats());
    }

    @PostMapping
    public ApiResponse<SystemConfigVO> create(@RequestBody SystemConfigRequest req, HttpSession session) {
        SessionContext.requireAdmin(session);
        return ApiResponse.ok("参数已新增", configService.create(req));
    }

    @PutMapping("/{configId}")
    public ApiResponse<SystemConfigVO> update(@PathVariable Long configId,
                                              @RequestBody SystemConfigUpdateRequest req,
                                              HttpSession session) {
        SessionContext.requireAdmin(session);
        return ApiResponse.ok("参数已保存", configService.update(configId, req));
    }

    @DeleteMapping("/{configId}")
    public ApiResponse<Void> delete(@PathVariable Long configId, HttpSession session) {
        SessionContext.requireAdmin(session);
        configService.delete(configId);
        return ApiResponse.ok("参数已删除", null);
    }
}
