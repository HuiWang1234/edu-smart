package com.smartedu.edusmart.common.mapper;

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
}
