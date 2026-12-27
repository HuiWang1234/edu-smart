package com.smartedu.edusmart.common.mapper;

import com.smartedu.edusmart.common.entity.SysUser;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface SysUserMapper {

    @Select("""
            SELECT u.*, r.role_code, r.role_name
            FROM sys_user u JOIN sys_role r ON u.role_id = r.role_id
            WHERE u.username = #{username}
            """)
    SysUser findByUsername(String username);

    @Select("""
            SELECT u.*, r.role_code, r.role_name
            FROM sys_user u JOIN sys_role r ON u.role_id = r.role_id
            WHERE u.user_id = #{userId}
            """)
    SysUser findById(Long userId);

    @Select("SELECT COUNT(*) FROM sys_user WHERE username = #{username}")
    int countByUsername(String username);

    @Select("SELECT COUNT(*) FROM sys_user WHERE student_no = #{studentNo}")
    int countByStudentNo(String studentNo);

    @Select("SELECT COUNT(*) FROM sys_user WHERE phone = #{phone}")
    int countByPhone(String phone);

    @Select("SELECT COUNT(*) FROM sys_user WHERE email = #{email}")
    int countByEmail(String email);

    @Insert("""
            INSERT INTO sys_user (
                username, password_hash, real_name, role_id, student_no, gender,
                phone, email, avatar_url, grade, major, status, audit_status, audit_remark
            ) VALUES (
                #{username}, #{passwordHash}, #{realName}, #{roleId}, #{studentNo}, #{gender}::enum_gender,
                #{phone}, #{email}, #{avatarUrl}, #{grade}, #{major},
                #{status}::enum_user_status, #{auditStatus}::enum_audit_status, #{auditRemark}
            )
            """)
    @Options(useGeneratedKeys = true, keyProperty = "userId")
    int insert(SysUser user);

    @Select("SELECT COUNT(*) FROM sys_user WHERE phone = #{phone} AND user_id <> #{userId}")
    int countPhoneExcludingSelf(@Param("phone") String phone, @Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM sys_user WHERE email = #{email} AND user_id <> #{userId}")
    int countEmailExcludingSelf(@Param("email") String email, @Param("userId") Long userId);

    @Update("""
            UPDATE sys_user
            SET real_name = #{realName}, gender = #{gender}::enum_gender, phone = #{phone},
                email = #{email}, grade = #{grade}, major = #{major}, updated_at = NOW()
            WHERE user_id = #{userId}
            """)
    int updateProfile(@Param("userId") Long userId,
                      @Param("realName") String realName,
                      @Param("gender") String gender,
                      @Param("phone") String phone,
                      @Param("email") String email,
                      @Param("grade") String grade,
                      @Param("major") String major);

    @Select("""
            <script>
            SELECT u.*, r.role_code, r.role_name
            FROM sys_user u JOIN sys_role r ON u.role_id = r.role_id
            WHERE 1 = 1
            <if test="auditStatus != null and auditStatus != '' and auditStatus != 'ALL'">
                AND u.audit_status = #{auditStatus}::enum_audit_status
            </if>
            <if test="keyword != null and keyword != ''">
                AND (u.username ILIKE CONCAT('%', #{keyword}, '%')
                     OR u.real_name ILIKE CONCAT('%', #{keyword}, '%')
                     OR u.student_no ILIKE CONCAT('%', #{keyword}, '%'))
            </if>
            ORDER BY CASE u.audit_status WHEN 'PENDING' THEN 0 WHEN 'REJECTED' THEN 1 ELSE 2 END,
                     u.created_at DESC
            </script>
            """)
    List<SysUser> listForAudit(@Param("auditStatus") String auditStatus,
                               @Param("keyword") String keyword);

    @Select("SELECT audit_status::TEXT AS status, COUNT(*) AS count FROM sys_user GROUP BY audit_status")
    List<Map<String, Object>> countByAuditStatus();

    @Update("""
            UPDATE sys_user
            SET audit_status = #{auditStatus}::enum_audit_status, audit_remark = #{auditRemark}, updated_at = NOW()
            WHERE user_id = #{userId}
            """)
    int updateAuditStatus(@Param("userId") Long userId,
                          @Param("auditStatus") String auditStatus,
                          @Param("auditRemark") String auditRemark);

    /** 可接收通知的有效用户（ACTIVE + APPROVED）；roleCode 为 ALL 时返回全部 */
    @Select("""
            <script>
            SELECT u.user_id FROM sys_user u JOIN sys_role r ON u.role_id = r.role_id
            WHERE u.status = 'ACTIVE'::enum_user_status
              AND u.audit_status = 'APPROVED'::enum_audit_status
            <if test="roleCode != null and roleCode != '' and roleCode != 'ALL'">
              AND r.role_code = #{roleCode}::enum_role_code
            </if>
            </script>
            """)
    List<Long> listActiveUserIdsByRole(String roleCode);
}
