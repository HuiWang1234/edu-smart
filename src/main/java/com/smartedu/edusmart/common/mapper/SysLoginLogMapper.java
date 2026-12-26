package com.smartedu.edusmart.common.mapper;

import com.smartedu.edusmart.common.entity.SysLoginLog;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;

@Mapper
public interface SysLoginLogMapper {

    @Insert("""
            INSERT INTO sys_login_log (
                user_id, username_attempt, login_ip, login_result, fail_reason
            ) VALUES (
                #{userId}, #{usernameAttempt},
                CASE WHEN #{loginIp} IS NULL OR #{loginIp} = '' THEN NULL ELSE CAST(#{loginIp} AS INET) END,
                #{loginResult}::enum_login_result, #{failReason}
            )
            """)
    @Options(useGeneratedKeys = true, keyProperty = "logId")
    int insert(SysLoginLog log);
}
