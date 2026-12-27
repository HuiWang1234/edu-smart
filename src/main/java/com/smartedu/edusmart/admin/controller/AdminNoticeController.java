package com.smartedu.edusmart.admin.controller;

import com.smartedu.edusmart.common.dto.ApiResponse;
import com.smartedu.edusmart.common.dto.NotificationPublishRequest;
import com.smartedu.edusmart.common.dto.PageResult;
import com.smartedu.edusmart.common.dto.RecipientVO;
import com.smartedu.edusmart.common.dto.SentNotificationVO;
import com.smartedu.edusmart.common.dto.UserVO;
import com.smartedu.edusmart.common.mapper.SysNotificationMapper;
import com.smartedu.edusmart.common.mapper.SysUserNotificationMapper;
import com.smartedu.edusmart.common.service.NotificationService;
import com.smartedu.edusmart.common.util.SessionContext;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 管理员端：通知发布、发送记录与收件人阅读明细 */
@RestController
@RequestMapping("/api/admin/notice")
@RequiredArgsConstructor
public class AdminNoticeController {

    private final NotificationService notificationService;
    private final SysNotificationMapper notificationMapper;
    private final SysUserNotificationMapper userNotificationMapper;

    @PostMapping("/publish")
    public ApiResponse<NotificationService.PublishResult> publish(
            @RequestBody NotificationPublishRequest req, HttpSession session) {
        UserVO current = SessionContext.requireAdmin(session);
        NotificationService.PublishResult result = notificationService.publish(req, current.userId());
        return ApiResponse.ok("通知已发布，送达 " + result.deliveredCount() + " 人", result);
    }

    @GetMapping("/records")
    public ApiResponse<PageResult<SentNotificationVO>> records(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String targetRole,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpSession session) {
        SessionContext.requireAdmin(session);
        return ApiResponse.ok(notificationService.sentRecords(keyword, targetRole, page, size));
    }

    @GetMapping("/records/{notificationId}/recipients")
    public ApiResponse<List<RecipientVO>> recipients(@PathVariable Long notificationId, HttpSession session) {
        SessionContext.requireAdmin(session);
        return ApiResponse.ok(notificationService.recipients(notificationId));
    }

    @GetMapping("/stats")
    public ApiResponse<Map<String, Object>> stats(HttpSession session) {
        SessionContext.requireAdmin(session);
        long delivered = userNotificationMapper.countAllDelivered();
        long unread = userNotificationMapper.countAllUnread();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalNotifications", notificationMapper.count());
        result.put("delivered", delivered);
        result.put("read", delivered - unread);
        result.put("unread", unread);
        return ApiResponse.ok(result);
    }
}
