package com.smartedu.edusmart.admin.controller;

import com.smartedu.edusmart.admin.dto.AccountStatusRequest;
import com.smartedu.edusmart.admin.dto.LoginLogVO;
import com.smartedu.edusmart.admin.dto.PasswordResetRequest;
import com.smartedu.edusmart.admin.service.AdminAccountService;
import com.smartedu.edusmart.common.dto.ApiResponse;
import com.smartedu.edusmart.common.dto.PageResult;
import com.smartedu.edusmart.common.dto.UserVO;
import com.smartedu.edusmart.common.util.SessionContext;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** 管理员端账号运维：账号启用停用、密码重置、登录记录 */
@RestController
@RequestMapping("/api/admin/account")
@RequiredArgsConstructor
public class AdminAccountController {

    private final AdminAccountService accountService;

    @GetMapping("/users")
    public ApiResponse<PageResult<UserVO>> listUsers(@RequestParam(required = false) String keyword,
                                                     @RequestParam(required = false) String roleCode,
                                                     @RequestParam(required = false) String status,
                                                     @RequestParam(defaultValue = "1") int page,
                                                     @RequestParam(defaultValue = "10") int size,
                                                     HttpSession session) {
        SessionContext.requireAdmin(session);
        return ApiResponse.ok(accountService.listUsers(keyword, roleCode, status, page, size));
    }

    @GetMapping("/stats")
    public ApiResponse<Map<String, Object>> stats(HttpSession session) {
        SessionContext.requireAdmin(session);
        return ApiResponse.ok(accountService.stats());
    }

    @PostMapping("/status")
    public ApiResponse<UserVO> updateStatus(@RequestBody AccountStatusRequest req, HttpSession session) {
        UserVO current = SessionContext.requireAdmin(session);
        return ApiResponse.ok("账号状态已更新", accountService.updateStatus(current, req));
    }

    @PostMapping("/reset-password")
    public ApiResponse<UserVO> resetPassword(@RequestBody PasswordResetRequest req, HttpSession session) {
        SessionContext.requireAdmin(session);
        return ApiResponse.ok("密码已重置", accountService.resetPassword(req));
    }

    @GetMapping("/login-logs")
    public ApiResponse<PageResult<LoginLogVO>> loginLogs(@RequestParam(required = false) String keyword,
                                                         @RequestParam(required = false) String result,
                                                         @RequestParam(defaultValue = "1") int page,
                                                         @RequestParam(defaultValue = "10") int size,
                                                         HttpSession session) {
        SessionContext.requireAdmin(session);
        return ApiResponse.ok(accountService.listLoginLogs(keyword, result, page, size));
    }
}
