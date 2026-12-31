package com.smartedu.edusmart.common.mapper;

import com.smartedu.edusmart.common.dto.SentNotificationVO;
import com.smartedu.edusmart.common.entity.SysNotification;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * sys_notification 基础映射；业务查询与扩展方法由各角色模块自行定义
 */
@Mapper
public interface SysNotificationMapper {

    @Insert("""
            INSERT INTO sys_notification (template_id, sender_id, title, content, target_role, target_user_id, biz_type, biz_id, jump_url)
            VALUES (#{templateId}, #{senderId}, #{title}, #{content}, #{targetRole}::enum_target_role, #{targetUserId}, #{bizType}, #{bizId}, #{jumpUrl})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "notificationId")
    int insert(SysNotification entity);

    @Select("SELECT * FROM sys_notification WHERE notification_id = #{notificationId}")
    SysNotification findById(Long notificationId);

    @Select("SELECT * FROM sys_notification ORDER BY notification_id DESC")
    List<SysNotification> listAll();

    @Select("SELECT COUNT(*) FROM sys_notification")
    int count();

    @Delete("DELETE FROM sys_notification WHERE notification_id = #{notificationId}")
    int deleteById(Long notificationId);

    /** 发送记录分页（含送达人数与已读人数） */
    @Select("""
            <script>
            SELECT n.notification_id, n.template_id, n.sender_id,
                   s.real_name AS sender_name, n.title, n.content,
                   n.target_role::TEXT AS target_role, n.target_user_id,
                   u.real_name AS target_user_name, n.biz_type, n.biz_id,
                   n.jump_url, n.publish_time,
                   COUNT(un.id) AS delivered_count,
                   COUNT(un.id) FILTER (WHERE un.is_read) AS read_count
            FROM sys_notification n
            LEFT JOIN sys_user s ON s.user_id = n.sender_id
            LEFT JOIN sys_user u ON u.user_id = n.target_user_id
            LEFT JOIN sys_user_notification un ON un.notification_id = n.notification_id
            <where>
              <if test="keyword != null and keyword != ''">
                (n.title ILIKE CONCAT('%', #{keyword}, '%')
                 OR n.content ILIKE CONCAT('%', #{keyword}, '%')
                 OR s.real_name ILIKE CONCAT('%', #{keyword}, '%'))
              </if>
              <if test="targetRole != null and targetRole != ''">
                AND n.target_role::TEXT = #{targetRole}
              </if>
            </where>
            GROUP BY n.notification_id, s.real_name, u.real_name
            ORDER BY n.publish_time DESC, n.notification_id DESC
            LIMIT #{size} OFFSET #{offset}
            </script>
            """)
    List<SentNotificationVO> listRecords(String keyword, String targetRole, int offset, int size);

    @Select("""
            <script>
            SELECT COUNT(*) FROM sys_notification n
            LEFT JOIN sys_user s ON s.user_id = n.sender_id
            <where>
              <if test="keyword != null and keyword != ''">
                (n.title ILIKE CONCAT('%', #{keyword}, '%')
                 OR n.content ILIKE CONCAT('%', #{keyword}, '%')
                 OR s.real_name ILIKE CONCAT('%', #{keyword}, '%'))
              </if>
              <if test="targetRole != null and targetRole != ''">
                AND n.target_role::TEXT = #{targetRole}
              </if>
            </where>
            </script>
            """)
    long countRecords(String keyword, String targetRole);
}
