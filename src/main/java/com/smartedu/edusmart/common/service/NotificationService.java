package com.smartedu.edusmart.common.service;

import com.smartedu.edusmart.common.constant.Dict;
import com.smartedu.edusmart.common.dto.*;
import com.smartedu.edusmart.common.entity.SysNotification;
import com.smartedu.edusmart.common.exception.BizException;
import com.smartedu.edusmart.common.mapper.SysNotificationMapper;
import com.smartedu.edusmart.common.mapper.SysNotificationTemplateMapper;
import com.smartedu.edusmart.common.mapper.SysUserMapper;
import com.smartedu.edusmart.common.mapper.SysUserNotificationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * 站内通知通用服务：发布、收件箱、未读状态、已读标记、发送记录与明细。
 * 三端共用，管理员端发布，教师/学生端收取。
 */
@Service
@RequiredArgsConstructor
public class NotificationService {

    private static final Set<String> TARGET_ROLES = Set.of(
            Dict.TargetRole.ADMIN, Dict.TargetRole.TEACHER,
            Dict.TargetRole.STUDENT, Dict.TargetRole.ALL
    );
    private static final Pattern PLACEHOLDER = Pattern.compile("\\$\\{[^}]+\\}");

    private final SysNotificationMapper notificationMapper;
    private final SysUserNotificationMapper userNotificationMapper;
    private final SysNotificationTemplateMapper templateMapper;
    private final SysUserMapper userMapper;

    /** 发布通知并写入收件箱（按角色群发或指定单个用户，二选一） */
    @Transactional
    public PublishResult publish(NotificationPublishRequest req, Long senderId) {
        if (req == null) throw new BizException(400, "请求参数不能为空");
        String title = clean(req.title());
        String content = clean(req.content());
        if (title.isEmpty() || title.length() > 255) {
            throw new BizException(400, "通知标题不能为空且不超过 255 个字符");
        }
        if (content.isEmpty() || content.length() > 4000) {
            throw new BizException(400, "通知内容不能为空且不超过 4000 个字符");
        }
        if (PLACEHOLDER.matcher(title).find() || PLACEHOLDER.matcher(content).find()) {
            throw new BizException(400, "通知标题或内容中仍有未替换的 ${...} 模板变量");
        }
        String jumpUrl = clean(req.jumpUrl());
        if (!jumpUrl.isEmpty() && (jumpUrl.length() > 512 || !jumpUrl.startsWith("/") || jumpUrl.startsWith("//"))) {
            throw new BizException(400, "跳转地址须为以 / 开头的站内路径");
        }
        if (req.templateId() != null && templateMapper.findById(req.templateId()) == null) {
            throw new BizException(400, "所选消息模板不存在");
        }

        boolean byUser = req.targetUserId() != null;
        boolean byRole = req.targetRole() != null && !req.targetRole().isBlank();
        if (byUser == byRole) {
            throw new BizException(400, "请二选一：按角色群发或指定单个接收用户");
        }

        List<Long> recipients;
        String targetRole;
        Long targetUserId;
        if (byUser) {
            targetRole = null;
            targetUserId = req.targetUserId();
            var target = userMapper.findById(targetUserId);
            if (target == null) throw new BizException(400, "指定的接收用户不存在");
            if (!Dict.UserStatus.ACTIVE.equals(target.getStatus())
                    || !Dict.AuditStatus.APPROVED.equals(target.getAuditStatus())) {
                throw new BizException(400, "指定的接收用户未启用或未通过审核");
            }
            recipients = targetUserId.equals(senderId) ? List.of() : List.of(targetUserId);
        } else {
            targetRole = req.targetRole().trim().toUpperCase();
            targetUserId = null;
            if (!TARGET_ROLES.contains(targetRole)) {
                throw new BizException(400, "接收角色须为 ADMIN、TEACHER、STUDENT 或 ALL");
            }
            recipients = userMapper.listActiveUserIdsByRole(targetRole).stream()
                    .filter(id -> !id.equals(senderId))
                    .toList();
        }
        if (recipients.isEmpty()) {
            throw new BizException(400, "没有符合条件的可发送对象");
        }

        SysNotification entity = new SysNotification();
        entity.setTemplateId(req.templateId());
        entity.setSenderId(senderId);
        entity.setTitle(title);
        entity.setContent(content);
        entity.setTargetRole(targetRole);
        entity.setTargetUserId(targetUserId);
        entity.setJumpUrl(jumpUrl.isEmpty() ? null : jumpUrl);
        notificationMapper.insert(entity);
        userNotificationMapper.batchInsert(entity.getNotificationId(), recipients);
        return new PublishResult(entity.getNotificationId(), recipients.size());
    }

    public PageResult<NotificationVO> inbox(Long userId, boolean onlyUnread, String bizType, int page, int size) {
        int p = Math.max(page, 1);
        int s = Math.min(Math.max(size, 1), 100);
        String type = trimToNull(bizType);
        long total = onlyUnread
                ? userNotificationMapper.countUnread(userId, type)
                : userNotificationMapper.countInbox(userId, type);
        List<NotificationVO> items = onlyUnread
                ? userNotificationMapper.listUnreadInbox(userId, type, (p - 1) * s, s)
                : userNotificationMapper.listInbox(userId, type, (p - 1) * s, s);
        return PageResult.of(items, total, p, s);
    }

    public long unreadCount(Long userId) {
        return userNotificationMapper.countUnread(userId, null);
    }

    public int markRead(Long id, Long userId) {
        if (id == null) throw new BizException(400, "缺少通知 ID");
        return userNotificationMapper.markRead(id, userId);
    }

    public int markAllRead(Long userId) {
        return userNotificationMapper.markAllRead(userId);
    }

    public PageResult<SentNotificationVO> sentRecords(String keyword, String targetRole, int page, int size) {
        int p = Math.max(page, 1);
        int s = Math.min(Math.max(size, 1), 100);
        String kw = trimToNull(keyword);
        String role = trimToNull(targetRole);
        long total = notificationMapper.countRecords(kw, role);
        List<SentNotificationVO> items = notificationMapper.listRecords(kw, role, (p - 1) * s, s);
        return PageResult.of(items, total, p, s);
    }

    public List<RecipientVO> recipients(Long notificationId) {
        if (notificationId == null) throw new BizException(400, "缺少通知 ID");
        return userNotificationMapper.listRecipients(notificationId);
    }

    public record PublishResult(Long notificationId, int deliveredCount) {
    }

    private static String clean(String s) {
        return s == null ? "" : s.trim();
    }

    private static String trimToNull(String s) {
        String t = clean(s);
        return t.isEmpty() ? null : t;
    }
}
