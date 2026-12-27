package com.smartedu.edusmart.admin.mapper;

import com.smartedu.edusmart.common.entity.SysSystemConfig;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 管理员端系统参数专用映射（基础 CRUD 见 common/mapper/SysSystemConfigMapper）
 */
@Mapper
public interface AdminConfigMapper {

    @Select("""
            <script>
            SELECT * FROM sys_system_config
            <where>
              <if test="keyword != null and keyword != ''">
                (config_key ILIKE CONCAT('%', #{keyword}, '%')
                 OR config_desc ILIKE CONCAT('%', #{keyword}, '%'))
              </if>
            </where>
            ORDER BY config_id ASC
            LIMIT #{size} OFFSET #{offset}
            </script>
            """)
    List<SysSystemConfig> list(String keyword, int offset, int size);

    @Select("""
            <script>
            SELECT COUNT(*) FROM sys_system_config
            <where>
              <if test="keyword != null and keyword != ''">
                (config_key ILIKE CONCAT('%', #{keyword}, '%')
                 OR config_desc ILIKE CONCAT('%', #{keyword}, '%'))
              </if>
            </where>
            </script>
            """)
    long count(String keyword);

    @Select("SELECT * FROM sys_system_config WHERE config_key = #{configKey}")
    SysSystemConfig findByKey(String configKey);

    @Insert("""
            INSERT INTO sys_system_config (config_key, config_value, config_desc)
            VALUES (#{configKey}, #{configValue}, #{configDesc})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "configId")
    int insert(SysSystemConfig entity);

    @Update("""
            UPDATE sys_system_config
            SET config_value = #{configValue}, config_desc = #{configDesc}
            WHERE config_id = #{configId}
            """)
    int update(SysSystemConfig entity);

    @Delete("DELETE FROM sys_system_config WHERE config_id = #{configId}")
    int deleteById(Long configId);
}
