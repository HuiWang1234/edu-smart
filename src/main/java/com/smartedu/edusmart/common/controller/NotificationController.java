package com.smartedu.edusmart.common.controller;

import com.smartedu.edusmart.common.dto.ApiResponse;
import com.smartedu.edusmart.common.dto.NotificationVO;
import com.smartedu.edusmart.common.dto.PageResult;
import com.smartedu.edusmart.common.dto.UserVO;
import com.smartedu.edusmart.common.service.NotificationService;
import com.smartedu.edusmart.common.util.SessionContext;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** 三端共用的站内通知收件箱与未读状态接口 */
@RestController
@RequestMapping("/api/notification")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/inbox")
    public ApiResponse<PageResult<NotificationVO>> inbox(
            @RequestParam(defaultValue = "false") boolean onlyUnread,
            @RequestParam(required = false) String bizType,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpSession session) {
        UserVO user = SessionContext.requireUser(session);
        return ApiResponse.ok(notificationService.inbox(user.userId(), onlyUnread, bizType, page, size));
    }

    @GetMapping("/unread-count")
    public ApiResponse<Map<String, Long>> unreadCount(HttpSession session) {
        UserVO user = SessionContext.requireUser(session);
        return ApiResponse.ok(Map.of("unreadCount", notificationService.unreadCount(user.userId())));
    }

    @PostMapping("/read/{id}")
    public ApiResponse<Map<String, Integer>> read(@PathVariable Long id, HttpSession session) {
        UserVO user = SessionContext.requireUser(session);
        return ApiResponse.ok("已标为已读",
                Map.of("updated", notificationService.markRead(id, user.userId())));
    }

    @PostMapping("/read-all")
    public ApiResponse<Map<String, Integer>> readAll(HttpSession session) {
        UserVO user = SessionContext.requireUser(session);
        return ApiResponse.ok("已全部标为已读",
                Map.of("updated", notificationService.markAllRead(user.userId())));
    }
}
