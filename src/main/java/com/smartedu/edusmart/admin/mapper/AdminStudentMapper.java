package com.smartedu.edusmart.admin.mapper;

import com.smartedu.edusmart.admin.dto.StudentAccountVO;
import com.smartedu.edusmart.common.entity.SysUser;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

/**
 * 管理员端「学生账号维护」专用查询：学生档案、班级关联、批量导入写入。
 * 启停与密码重置复用 admin/mapper/AdminAccountMapper，不重复实现。
 */
@Mapper
public interface AdminStudentMapper {

    @Select("""
            <script>
            SELECT u.user_id, u.username, u.real_name, u.student_no, u.gender::TEXT AS gender,
                   u.phone, u.email, u.grade, u.major,
                   u.status::TEXT AS status, u.audit_status::TEXT AS audit_status, u.created_at,
                   c.class_id, c.class_name
            FROM sys_user u
            JOIN sys_role r ON u.role_id = r.role_id
            LEFT JOIN edu_class_student cs ON cs.user_id = u.user_id
            LEFT JOIN edu_class c ON c.class_id = cs.class_id
            WHERE r.role_code = 'STUDENT'::enum_role_code
            <if test="classId != null and classId != '' and classId != 'ALL'">
              <choose>
                <when test="classId == 'UNASSIGNED'">AND cs.class_id IS NULL</when>
                <otherwise>AND cs.class_id = #{classId}::BIGINT</otherwise>
              </choose>
            </if>
            <if test="grade != null and grade != '' and grade != 'ALL'">
              AND u.grade = #{grade}
            </if>
            <if test="status != null and status != '' and status != 'ALL'">
              AND u.status = #{status}::enum_user_status
            </if>
            <if test="keyword != null and keyword != ''">
              AND (u.username ILIKE CONCAT('%', #{keyword}, '%')
                   OR u.real_name ILIKE CONCAT('%', #{keyword}, '%')
                   OR u.student_no ILIKE CONCAT('%', #{keyword}, '%')
                   OR u.phone ILIKE CONCAT('%', #{keyword}, '%')
                   OR c.class_name ILIKE CONCAT('%', #{keyword}, '%'))
            </if>
            ORDER BY u.student_no ASC NULLS LAST, u.user_id ASC
            LIMIT #{size} OFFSET #{offset}
            </script>
            """)
    List<StudentAccountVO> listStudents(@Param("keyword") String keyword,
                                        @Param("classId") String classId,
                                        @Param("grade") String grade,
                                        @Param("status") String status,
                                        @Param("offset") int offset,
                                        @Param("size") int size);

    @Select("""
            <script>
            SELECT COUNT(*)
            FROM sys_user u
            JOIN sys_role r ON u.role_id = r.role_id
            LEFT JOIN edu_class_student cs ON cs.user_id = u.user_id
            LEFT JOIN edu_class c ON c.class_id = cs.class_id
            WHERE r.role_code = 'STUDENT'::enum_role_code
            <if test="classId != null and classId != '' and classId != 'ALL'">
              <choose>
                <when test="classId == 'UNASSIGNED'">AND cs.class_id IS NULL</when>
                <otherwise>AND cs.class_id = #{classId}::BIGINT</otherwise>
              </choose>
            </if>
            <if test="grade != null and grade != '' and grade != 'ALL'">
              AND u.grade = #{grade}
            </if>
            <if test="status != null and status != '' and status != 'ALL'">
              AND u.status = #{status}::enum_user_status
            </if>
            <if test="keyword != null and keyword != ''">
              AND (u.username ILIKE CONCAT('%', #{keyword}, '%')
                   OR u.real_name ILIKE CONCAT('%', #{keyword}, '%')
                   OR u.student_no ILIKE CONCAT('%', #{keyword}, '%')
                   OR u.phone ILIKE CONCAT('%', #{keyword}, '%')
                   OR c.class_name ILIKE CONCAT('%', #{keyword}, '%'))
            </if>
            </script>
            """)
    long countStudents(@Param("keyword") String keyword,
                       @Param("classId") String classId,
                       @Param("grade") String grade,
                       @Param("status") String status);

    @Select("""
            SELECT u.user_id, u.username, u.real_name, u.student_no, u.gender::TEXT AS gender,
                   u.phone, u.email, u.grade, u.major,
                   u.status::TEXT AS status, u.audit_status::TEXT AS audit_status, u.created_at,
                   c.class_id, c.class_name
            FROM sys_user u
            JOIN sys_role r ON u.role_id = r.role_id
            LEFT JOIN edu_class_student cs ON cs.user_id = u.user_id
            LEFT JOIN edu_class c ON c.class_id = cs.class_id
            WHERE u.user_id = #{userId} AND r.role_code = 'STUDENT'::enum_role_code
            """)
    StudentAccountVO findStudentById(Long userId);

    @Select("SELECT COUNT(*) FROM sys_user WHERE username = #{username} AND user_id <> #{userId}")
    int countUsernameExcludingSelf(@Param("username") String username, @Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM sys_user WHERE student_no = #{studentNo} AND user_id <> #{userId}")
    int countStudentNoExcludingSelf(@Param("studentNo") String studentNo, @Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM edu_class WHERE class_id = #{classId}")
    int countClassById(Long classId);

    @Select("SELECT class_id FROM edu_class WHERE class_name = #{className} ORDER BY class_id LIMIT 1")
    Long findClassIdByName(String className);

    @Select("""
            SELECT
                (SELECT COUNT(*) FROM sys_user u JOIN sys_role r ON u.role_id = r.role_id
                  WHERE r.role_code = 'STUDENT') AS total_students,
                (SELECT COUNT(*) FROM sys_user u JOIN sys_role r ON u.role_id = r.role_id
                  JOIN edu_class_student cs ON cs.user_id = u.user_id
                  WHERE r.role_code = 'STUDENT') AS assigned_students,
                (SELECT COUNT(*) FROM sys_user u JOIN sys_role r ON u.role_id = r.role_id
                  LEFT JOIN edu_class_student cs ON cs.user_id = u.user_id
                  WHERE r.role_code = 'STUDENT' AND cs.class_id IS NULL) AS unassigned_students,
                (SELECT COUNT(*) FROM sys_user u JOIN sys_role r ON u.role_id = r.role_id
                  WHERE r.role_code = 'STUDENT' AND u.status = 'DISABLED') AS disabled_students
            """)
    Map<String, Object> stats();

    @Insert("""
            INSERT INTO sys_user (
                username, password_hash, real_name, role_id, student_no, gender,
                phone, email, grade, major, status, audit_status
            ) VALUES (
                #{username}, #{passwordHash}, #{realName},
                (SELECT role_id FROM sys_role WHERE role_code = 'STUDENT'),
                #{studentNo}, #{gender}::enum_gender, #{phone}, #{email}, #{grade}, #{major},
                'ACTIVE'::enum_user_status, 'APPROVED'::enum_audit_status
            )
            """)
    @Options(useGeneratedKeys = true, keyProperty = "userId")
    int insertStudent(SysUser user);

    @Update("""
            UPDATE sys_user
            SET username = #{username}, real_name = #{realName}, student_no = #{studentNo},
                gender = #{gender}::enum_gender, phone = #{phone}, email = #{email},
                grade = #{grade}, major = #{major}, updated_at = NOW()
            WHERE user_id = #{userId}
            """)
    int updateStudent(@Param("userId") Long userId,
                      @Param("username") String username,
                      @Param("realName") String realName,
                      @Param("studentNo") String studentNo,
                      @Param("gender") String gender,
                      @Param("phone") String phone,
                      @Param("email") String email,
                      @Param("grade") String grade,
                      @Param("major") String major);

    @Delete("DELETE FROM edu_class_student WHERE user_id = #{userId}")
    int clearClassLink(Long userId);

    @Insert("INSERT INTO edu_class_student (class_id, user_id) VALUES (#{classId}, #{userId})")
    int insertClassLink(@Param("classId") Long classId, @Param("userId") Long userId);
}
