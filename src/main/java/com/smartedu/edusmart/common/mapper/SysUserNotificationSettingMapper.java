package com.smartedu.edusmart.common.mapper;

import com.smartedu.edusmart.common.entity.SysUserNotificationSetting;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * sys_user_notification_setting 基础映射；业务查询与扩展方法由各角色模块自行定义
 */
@Mapper
public interface SysUserNotificationSettingMapper {

    @Insert("""
            INSERT INTO sys_user_notification_setting (user_id)
            VALUES (#{userId})
            """)
    int insert(SysUserNotificationSetting entity);

    @Select("SELECT * FROM sys_user_notification_setting WHERE user_id = #{userId}")
    SysUserNotificationSetting findById(Long userId);

    @Select("SELECT * FROM sys_user_notification_setting ORDER BY user_id DESC")
    List<SysUserNotificationSetting> listAll();

    @Select("SELECT COUNT(*) FROM sys_user_notification_setting")
    int count();

    @Delete("DELETE FROM sys_user_notification_setting WHERE user_id = #{userId}")
    int deleteById(Long userId);

    /** 不存在则插入，存在则更新四项提醒开关（PostgreSQL upsert） */
    @Insert("""
            INSERT INTO sys_user_notification_setting
                (user_id, homework_remind, exam_remind, lab_remind, grade_remind)
            VALUES
                (#{userId}, #{homeworkRemind}, #{examRemind}, #{labRemind}, #{gradeRemind})
            ON CONFLICT (user_id) DO UPDATE SET
                homework_remind = EXCLUDED.homework_remind,
                exam_remind    = EXCLUDED.exam_remind,
                lab_remind     = EXCLUDED.lab_remind,
                grade_remind   = EXCLUDED.grade_remind
            """)
    int upsert(SysUserNotificationSetting entity);
}
