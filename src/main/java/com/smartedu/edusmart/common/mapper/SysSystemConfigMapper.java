package com.smartedu.edusmart.common.mapper;

import com.smartedu.edusmart.common.entity.SysSystemConfig;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * sys_system_config 基础映射；业务查询与扩展方法由各角色模块自行定义
 */
@Mapper
public interface SysSystemConfigMapper {

    @Insert("""
            INSERT INTO sys_system_config (config_key, config_value, config_desc)
            VALUES (#{configKey}, #{configValue}, #{configDesc})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "configId")
    int insert(SysSystemConfig entity);

    @Select("SELECT * FROM sys_system_config WHERE config_id = #{configId}")
    SysSystemConfig findById(Long configId);

    @Select("SELECT * FROM sys_system_config WHERE config_key = #{configKey}")
    SysSystemConfig findByKey(String configKey);

    @Select("SELECT * FROM sys_system_config ORDER BY config_id DESC")
    List<SysSystemConfig> listAll();

    @Select("SELECT COUNT(*) FROM sys_system_config")
    int count();

    @Delete("DELETE FROM sys_system_config WHERE config_id = #{configId}")
    int deleteById(Long configId);
}
