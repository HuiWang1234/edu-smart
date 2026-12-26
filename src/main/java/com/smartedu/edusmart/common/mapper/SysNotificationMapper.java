package com.smartedu.edusmart.common.mapper;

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
}
