package com.smartedu.edusmart.admin.mapper;

import com.smartedu.edusmart.admin.dto.ClassCourseVO;
import com.smartedu.edusmart.admin.dto.ClassStudentVO;
import com.smartedu.edusmart.admin.dto.ClassVO;
import com.smartedu.edusmart.common.entity.EduClass;
import com.smartedu.edusmart.common.entity.SysUser;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

/**
 * 管理员端「班级与学生」专用映射：按年级/专业分组、详情、创建、学号关联与名单导出。
 * common 层基础 CRUD（EduClassMapper / EduClassStudentMapper）只复用不修改。
 */
@Mapper
public interface AdminClassMapper {

    @Select("""
            <script>
            SELECT c.class_id, c.class_name, c.grade, c.major, c.head_teacher_id,
                   u.real_name AS head_teacher_name, u.username AS head_teacher_username,
                   c.founded_at, c.created_at,
                   (SELECT COUNT(*) FROM edu_class_student cs WHERE cs.class_id = c.class_id) AS student_count
            FROM edu_class c
            LEFT JOIN sys_user u ON u.user_id = c.head_teacher_id
            <where>
              <if test="grade != null and grade != '' and grade != 'ALL'">
                AND c.grade = #{grade}
              </if>
              <if test="major != null and major != '' and major != 'ALL'">
                AND c.major = #{major}
              </if>
              <if test="keyword != null and keyword != ''">
                AND (c.class_name ILIKE CONCAT('%', #{keyword}, '%')
                     OR c.grade ILIKE CONCAT('%', #{keyword}, '%')
                     OR c.major ILIKE CONCAT('%', #{keyword}, '%')
                     OR u.real_name ILIKE CONCAT('%', #{keyword}, '%')
                     OR u.username ILIKE CONCAT('%', #{keyword}, '%'))
              </if>
            </where>
            ORDER BY c.grade DESC, c.major ASC, c.class_name ASC, c.class_id ASC
            </script>
            """)
    List<ClassVO> listClasses(@Param("grade") String grade,
                              @Param("major") String major,
                              @Param("keyword") String keyword);

    @Select("""
            SELECT c.class_id, c.class_name, c.grade, c.major, c.head_teacher_id,
                   u.real_name AS head_teacher_name, u.username AS head_teacher_username,
                   c.founded_at, c.created_at,
                   (SELECT COUNT(*) FROM edu_class_student cs WHERE cs.class_id = c.class_id) AS student_count
            FROM edu_class c
            LEFT JOIN sys_user u ON u.user_id = c.head_teacher_id
            WHERE c.class_id = #{classId}
            """)
    ClassVO findClassById(Long classId);

    @Select("SELECT DISTINCT grade FROM edu_class WHERE grade IS NOT NULL ORDER BY grade DESC")
    List<String> listGrades();

    @Select("SELECT DISTINCT major FROM edu_class WHERE major IS NOT NULL ORDER BY major ASC")
    List<String> listMajors();

    @Select("""
            SELECT u.user_id, u.username, u.real_name
            FROM sys_user u JOIN sys_role r ON u.role_id = r.role_id
            WHERE r.role_code = 'TEACHER'
              AND u.status = 'ACTIVE' AND u.audit_status = 'APPROVED'
            ORDER BY u.user_id ASC
            """)
    List<Map<String, Object>> listTeacherOptions();

    @Select("""
            SELECT u.user_id, u.username, u.student_no, u.real_name,
                   u.gender::TEXT AS gender, u.phone, u.email, u.grade, u.major,
                   u.status::TEXT AS status, u.audit_status::TEXT AS audit_status
            FROM edu_class_student cs
            JOIN sys_user u ON u.user_id = cs.user_id
            WHERE cs.class_id = #{classId}
            ORDER BY u.student_no ASC NULLS LAST, u.user_id ASC
            """)
    List<ClassStudentVO> listStudents(Long classId);

    @Select("""
            SELECT c.course_id, c.course_code, c.course_name, c.teacher_id,
                   t.real_name AS teacher_name, c.status::TEXT AS status
            FROM edu_course_class cc
            JOIN edu_course c ON c.course_id = cc.course_id
            LEFT JOIN sys_user t ON t.user_id = c.teacher_id
            WHERE cc.class_id = #{classId}
            ORDER BY c.course_id ASC
            """)
    List<ClassCourseVO> listCourses(Long classId);

    @Select("""
            SELECT u.user_id, u.username, u.real_name, u.role_id, r.role_code, r.role_name,
                   u.student_no, u.phone, u.email, u.grade, u.major,
                   u.status::TEXT AS status, u.audit_status::TEXT AS audit_status
            FROM sys_user u JOIN sys_role r ON u.role_id = r.role_id
            WHERE u.student_no = #{studentNo}
            """)
    SysUser findUserByStudentNo(String studentNo);

    @Select("""
            SELECT c.class_id, c.class_name
            FROM edu_class_student cs JOIN edu_class c ON c.class_id = cs.class_id
            WHERE cs.user_id = #{userId}
            LIMIT 1
            """)
    ClassVO findClassOfUser(Long userId);

    @Select("""
            SELECT u.user_id, u.username, u.real_name, u.role_id, r.role_code, r.role_name,
                   u.status::TEXT AS status, u.audit_status::TEXT AS audit_status
            FROM sys_user u JOIN sys_role r ON u.role_id = r.role_id
            WHERE u.user_id = #{userId}
            """)
    SysUser findUserWithRoleById(Long userId);

    @Select("SELECT * FROM edu_class WHERE class_name = #{className} AND grade = #{grade} AND major = #{major}")
    EduClass findByNaturalKey(@Param("className") String className,
                              @Param("grade") String grade,
                              @Param("major") String major);

    @Insert("""
            INSERT INTO edu_class (class_name, grade, major, head_teacher_id, founded_at)
            VALUES (#{className}, #{grade}, #{major}, #{headTeacherId}, #{foundedAt})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "classId")
    int insertClass(EduClass entity);

    @Insert("INSERT INTO edu_class_student (class_id, user_id) VALUES (#{classId}, #{userId})")
    int insertClassStudent(@Param("classId") Long classId, @Param("userId") Long userId);

    @Delete("DELETE FROM edu_class_student WHERE class_id = #{classId} AND user_id = #{userId}")
    int deleteClassStudent(@Param("classId") Long classId, @Param("userId") Long userId);

    @Select("""
            SELECT
                (SELECT COUNT(*) FROM edu_class) AS total_classes,
                (SELECT COUNT(DISTINCT user_id) FROM edu_class_student) AS total_students,
                (SELECT COUNT(*) FROM (SELECT DISTINCT grade, major FROM edu_class) g) AS total_groups,
                (SELECT COUNT(*) FROM edu_class WHERE head_teacher_id IS NULL) AS no_head_teacher
            """)
    Map<String, Object> stats();
}
