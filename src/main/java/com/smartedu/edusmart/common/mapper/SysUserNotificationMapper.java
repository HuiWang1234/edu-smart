package com.smartedu.edusmart.common.mapper;

import com.smartedu.edusmart.common.dto.NotificationVO;
import com.smartedu.edusmart.common.dto.RecipientVO;
import com.smartedu.edusmart.common.entity.SysUserNotification;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * sys_user_notification 基础映射；业务查询与扩展方法由各角色模块自行定义
 */
@Mapper
public interface SysUserNotificationMapper {

    @Insert("""
            INSERT INTO sys_user_notification (notification_id, user_id, read_at)
            VALUES (#{notificationId}, #{userId}, #{readAt})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SysUserNotification entity);

    @Select("SELECT * FROM sys_user_notification WHERE id = #{id}")
    SysUserNotification findById(Long id);

    @Select("SELECT * FROM sys_user_notification ORDER BY id DESC")
    List<SysUserNotification> listAll();

    @Select("SELECT COUNT(*) FROM sys_user_notification")
    int count();

    @Delete("DELETE FROM sys_user_notification WHERE id = #{id}")
    int deleteById(Long id);

    /** 收件箱（全部，可按业务类型筛选） */
    @Select("""
            <script>
            SELECT un.id, un.notification_id, un.user_id, un.is_read, un.read_at,
                   n.title, n.content, n.target_role::TEXT AS target_role,
                   n.biz_type, n.biz_id, n.jump_url, n.publish_time, s.real_name AS sender_name
            FROM sys_user_notification un
            JOIN sys_notification n ON n.notification_id = un.notification_id
            LEFT JOIN sys_user s ON s.user_id = n.sender_id
            WHERE un.user_id = #{userId}
            <if test="bizType != null and bizType != ''">
              AND n.biz_type = #{bizType}
            </if>
            ORDER BY n.publish_time DESC, un.notification_id DESC
            LIMIT #{size} OFFSET #{offset}
            </script>
            """)
    List<NotificationVO> listInbox(Long userId, String bizType, int offset, int size);

    /** 收件箱（仅未读，可按业务类型筛选） */
    @Select("""
            <script>
            SELECT un.id, un.notification_id, un.user_id, un.is_read, un.read_at,
                   n.title, n.content, n.target_role::TEXT AS target_role,
                   n.biz_type, n.biz_id, n.jump_url, n.publish_time, s.real_name AS sender_name
            FROM sys_user_notification un
            JOIN sys_notification n ON n.notification_id = un.notification_id
            LEFT JOIN sys_user s ON s.user_id = n.sender_id
            WHERE un.user_id = #{userId} AND un.is_read = FALSE
            <if test="bizType != null and bizType != ''">
              AND n.biz_type = #{bizType}
            </if>
            ORDER BY n.publish_time DESC, un.notification_id DESC
            LIMIT #{size} OFFSET #{offset}
            </script>
            """)
    List<NotificationVO> listUnreadInbox(Long userId, String bizType, int offset, int size);

    @Select("""
            <script>
            SELECT COUNT(*) FROM sys_user_notification un
            JOIN sys_notification n ON n.notification_id = un.notification_id
            WHERE un.user_id = #{userId}
            <if test="bizType != null and bizType != ''">
              AND n.biz_type = #{bizType}
            </if>
            </script>
            """)
    long countInbox(Long userId, String bizType);

    @Select("""
            <script>
            SELECT COUNT(*) FROM sys_user_notification un
            JOIN sys_notification n ON n.notification_id = un.notification_id
            WHERE un.user_id = #{userId} AND un.is_read = FALSE
            <if test="bizType != null and bizType != ''">
              AND n.biz_type = #{bizType}
            </if>
            </script>
            """)
    long countUnread(Long userId, String bizType);

    @Select("SELECT COUNT(*) FROM sys_user_notification")
    long countAllDelivered();

    @Select("SELECT COUNT(*) FROM sys_user_notification WHERE is_read = FALSE")
    long countAllUnread();

    @Update("""
            UPDATE sys_user_notification
            SET is_read = TRUE, read_at = NOW()
            WHERE id = #{id} AND user_id = #{userId} AND is_read = FALSE
            """)
    int markRead(Long id, Long userId);

    @Update("""
            UPDATE sys_user_notification
            SET is_read = TRUE, read_at = NOW()
            WHERE user_id = #{userId} AND is_read = FALSE
            """)
    int markAllRead(Long userId);

    /** 发布通知时批量写入收件箱 */
    @Insert("""
            <script>
            INSERT INTO sys_user_notification (notification_id, user_id)
            VALUES
            <foreach collection='userIds' item='uid' separator=','>
              (#{notificationId}, #{uid})
            </foreach>
            </script>
            """)
    int batchInsert(Long notificationId, List<Long> userIds);

    /** 某条通知的收件人与已读明细 */
    @Select("""
            SELECT un.id, un.user_id, u.username, u.real_name,
                   r.role_name, un.is_read, un.read_at
            FROM sys_user_notification un
            JOIN sys_user u ON u.user_id = un.user_id
            JOIN sys_role r ON r.role_id = u.role_id
            WHERE un.notification_id = #{notificationId}
            ORDER BY un.is_read ASC, u.user_id ASC
            """)
    List<RecipientVO> listRecipients(Long notificationId);
}
