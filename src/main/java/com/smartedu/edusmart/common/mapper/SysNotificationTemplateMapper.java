package com.smartedu.edusmart.common.mapper;

import com.smartedu.edusmart.common.entity.SysNotificationTemplate;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * sys_notification_template 基础映射；业务查询与扩展方法由各角色模块自行定义
 */
@Mapper
public interface SysNotificationTemplateMapper {

    @Insert("""
            INSERT INTO sys_notification_template (template_code, template_name, title_template, content_template)
            VALUES (#{templateCode}, #{templateName}, #{titleTemplate}, #{contentTemplate})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "templateId")
    int insert(SysNotificationTemplate entity);

    @Select("SELECT * FROM sys_notification_template WHERE template_id = #{templateId}")
    SysNotificationTemplate findById(Long templateId);

    @Select("SELECT * FROM sys_notification_template ORDER BY template_id DESC")
    List<SysNotificationTemplate> listAll();

    @Select("SELECT COUNT(*) FROM sys_notification_template")
    int count();

    @Delete("DELETE FROM sys_notification_template WHERE template_id = #{templateId}")
    int deleteById(Long templateId);
}
