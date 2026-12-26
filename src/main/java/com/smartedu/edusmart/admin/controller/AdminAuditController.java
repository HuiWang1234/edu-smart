package com.smartedu.edusmart.admin.controller;

import com.smartedu.edusmart.common.dto.ApiResponse;
import com.smartedu.edusmart.admin.dto.AuditDecision;
import com.smartedu.edusmart.common.dto.UserVO;
import com.smartedu.edusmart.admin.service.AdminAuditService;
import com.smartedu.edusmart.common.util.SessionContext;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/audit")
@RequiredArgsConstructor
public class AdminAuditController {

    private final AdminAuditService auditService;

    @GetMapping("/users")
    public ApiResponse<List<UserVO>> listUsers(@RequestParam(required = false) String auditStatus,
                                               @RequestParam(required = false) String keyword,
                                               HttpSession session) {
        SessionContext.requireAdmin(session);
        return ApiResponse.ok(auditService.listUsers(auditStatus, keyword));
    }

    @GetMapping("/stats")
    public ApiResponse<Map<String, Object>> stats(HttpSession session) {
        SessionContext.requireAdmin(session);
        return ApiResponse.ok(auditService.stats());
    }

    @PostMapping("/decide")
    public ApiResponse<UserVO> decide(@RequestBody AuditDecision decision, HttpSession session) {
        SessionContext.requireAdmin(session);
        return ApiResponse.ok("审核已提交", auditService.decide(decision));
    }
}
