package com.smartedu.edusmart.admin.mapper;

import com.smartedu.edusmart.admin.dto.LoginLogVO;
import com.smartedu.edusmart.common.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

/**
 * 管理员端「账号运维」专用查询：账号启停、密码重置、登录记录。
 * common 层只复用不修改，业务专用 SQL 放在本角色包内。
 */
@Mapper
public interface AdminAccountMapper {

    @Select("""
            <script>
            SELECT u.*, r.role_code, r.role_name
            FROM sys_user u JOIN sys_role r ON u.role_id = r.role_id
            WHERE 1 = 1
            <if test="keyword != null and keyword != ''">
                AND (u.username ILIKE CONCAT('%', #{keyword}, '%')
                     OR u.real_name ILIKE CONCAT('%', #{keyword}, '%')
                     OR u.student_no ILIKE CONCAT('%', #{keyword}, '%')
                     OR u.phone ILIKE CONCAT('%', #{keyword}, '%'))
            </if>
            <if test="roleCode != null and roleCode != '' and roleCode != 'ALL'">
                AND r.role_code = #{roleCode}::enum_role_code
            </if>
            <if test="status != null and status != '' and status != 'ALL'">
                AND u.status = #{status}::enum_user_status
            </if>
            ORDER BY u.user_id DESC
            LIMIT #{size} OFFSET #{offset}
            </script>
            """)
    List<SysUser> listUsers(@Param("keyword") String keyword,
                            @Param("roleCode") String roleCode,
                            @Param("status") String status,
                            @Param("offset") int offset,
                            @Param("size") int size);

    @Select("""
            <script>
            SELECT COUNT(*)
            FROM sys_user u JOIN sys_role r ON u.role_id = r.role_id
            WHERE 1 = 1
            <if test="keyword != null and keyword != ''">
                AND (u.username ILIKE CONCAT('%', #{keyword}, '%')
                     OR u.real_name ILIKE CONCAT('%', #{keyword}, '%')
                     OR u.student_no ILIKE CONCAT('%', #{keyword}, '%')
                     OR u.phone ILIKE CONCAT('%', #{keyword}, '%'))
            </if>
            <if test="roleCode != null and roleCode != '' and roleCode != 'ALL'">
                AND r.role_code = #{roleCode}::enum_role_code
            </if>
            <if test="status != null and status != '' and status != 'ALL'">
                AND u.status = #{status}::enum_user_status
            </if>
            </script>
            """)
    long countUsers(@Param("keyword") String keyword,
                    @Param("roleCode") String roleCode,
                    @Param("status") String status);

    @Update("""
            UPDATE sys_user
            SET status = #{status}::enum_user_status, updated_at = NOW()
            WHERE user_id = #{userId}
            """)
    int updateStatus(@Param("userId") Long userId, @Param("status") String status);

    @Update("""
            UPDATE sys_user
            SET password_hash = #{passwordHash}, updated_at = NOW()
            WHERE user_id = #{userId}
            """)
    int updatePasswordHash(@Param("userId") Long userId, @Param("passwordHash") String passwordHash);

    @Select("""
            <script>
            SELECT l.log_id, l.user_id, l.username_attempt, u.real_name,
                   SPLIT_PART(l.login_ip::TEXT, '/', 1) AS login_ip, l.login_result::TEXT AS login_result,
                   l.fail_reason, l.login_time
            FROM sys_login_log l LEFT JOIN sys_user u ON u.user_id = l.user_id
            WHERE 1 = 1
            <if test="keyword != null and keyword != ''">
                AND (l.username_attempt ILIKE CONCAT('%', #{keyword}, '%')
                     OR l.fail_reason ILIKE CONCAT('%', #{keyword}, '%')
                     OR l.login_ip::TEXT ILIKE CONCAT('%', #{keyword}, '%')
                     OR u.real_name ILIKE CONCAT('%', #{keyword}, '%'))
            </if>
            <if test="result != null and result != '' and result != 'ALL'">
                AND l.login_result = #{result}::enum_login_result
            </if>
            ORDER BY l.login_time DESC, l.log_id DESC
            LIMIT #{size} OFFSET #{offset}
            </script>
            """)
    List<LoginLogVO> listLoginLogs(@Param("keyword") String keyword,
                                   @Param("result") String result,
                                   @Param("offset") int offset,
                                   @Param("size") int size);

    @Select("""
            <script>
            SELECT COUNT(*)
            FROM sys_login_log l LEFT JOIN sys_user u ON u.user_id = l.user_id
            WHERE 1 = 1
            <if test="keyword != null and keyword != ''">
                AND (l.username_attempt ILIKE CONCAT('%', #{keyword}, '%')
                     OR l.fail_reason ILIKE CONCAT('%', #{keyword}, '%')
                     OR l.login_ip::TEXT ILIKE CONCAT('%', #{keyword}, '%')
                     OR u.real_name ILIKE CONCAT('%', #{keyword}, '%'))
            </if>
            <if test="result != null and result != '' and result != 'ALL'">
                AND l.login_result = #{result}::enum_login_result
            </if>
            </script>
            """)
    long countLoginLogs(@Param("keyword") String keyword, @Param("result") String result);

    @Select("""
            SELECT
                (SELECT COUNT(*) FROM sys_user) AS total_users,
                (SELECT COUNT(*) FROM sys_user WHERE status = 'ACTIVE') AS active_users,
                (SELECT COUNT(*) FROM sys_user WHERE status = 'DISABLED') AS disabled_users,
                (SELECT COUNT(*) FROM sys_login_log) AS total_logs,
                (SELECT COUNT(*) FROM sys_login_log
                  WHERE login_result = 'SUCCESS' AND login_time >= date_trunc('day', NOW())) AS today_success,
                (SELECT COUNT(*) FROM sys_login_log
                  WHERE login_result = 'FAIL' AND login_time >= date_trunc('day', NOW())) AS today_fail
            """)
    Map<String, Object> accountStats();
}
