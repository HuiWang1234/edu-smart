package com.smartedu.edusmart.student.studentb.mapper;

import com.smartedu.edusmart.student.studentb.dto.CenterClassVO;
import com.smartedu.edusmart.student.studentb.dto.CenterCourseVO;
import com.smartedu.edusmart.student.studentb.dto.CenterGradeVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 学生端「个人中心」专用映射：我的班级、班级课程、成绩与实验记录联表查询。
 * common 层基础 CRUD 只复用不修改。
 */
@Mapper
public interface StudentCenterMapper {

    /** 当前学生所在班级（含班主任姓名；按班级可多班，此处按最早班级取） */
    @Select("""
            SELECT c.class_id AS classId, c.class_name AS className,
                   c.grade AS grade, c.major AS major,
                   c.founded_at AS foundedAt,
                   t.real_name AS headTeacherName
            FROM edu_class_student cs
            JOIN edu_class c ON c.class_id = cs.class_id
            LEFT JOIN sys_user t ON t.user_id = c.head_teacher_id
            WHERE cs.user_id = #{userId}
            ORDER BY c.class_id ASC
            """)
    List<CenterClassVO> listClasses(Long userId);

    /** 指定班级关联的课程（含授课教师姓名） */
    @Select("""
            SELECT c.course_id AS courseId, c.course_code AS courseCode,
                   c.course_name AS courseName,
                   t.real_name AS teacherName,
                   c.status::TEXT AS status
            FROM edu_course_class cc
            JOIN edu_course c ON c.course_id = cc.course_id
            LEFT JOIN sys_user t ON t.user_id = c.teacher_id
            WHERE cc.class_id = #{classId}
            ORDER BY c.course_id ASC
            """)
    List<CenterCourseVO> listCourses(Long classId);

    /** 作业成绩明细（当前学生） */
    @Select("""
            SELECT 'HOMEWORK' AS category, h.homework_id AS bizId, h.title AS title,
                   c.course_name AS courseName,
                   s.status::TEXT AS status, s.score AS score,
                   CAST(100 AS numeric) AS fullScore,
                   NULL AS passedCount, NULL AS totalCount,
                   s.comment AS comment, s.submit_time AS submitTime, s.graded_at AS gradedAt
            FROM hw_submission s
            JOIN hw_homework h ON h.homework_id = s.homework_id
            LEFT JOIN edu_course c ON c.course_id = h.course_id
            WHERE s.student_id = #{userId}
            ORDER BY s.submit_time DESC NULLS LAST, s.submission_id DESC
            """)
    List<CenterGradeVO> listHomeworkGrades(Long userId);

    /** 考试成绩明细（当前学生） */
    @Select("""
            SELECT 'EXAM' AS category, e.exam_id AS bizId, e.name AS title,
                   c.course_name AS courseName,
                   s.status::TEXT AS status, s.total_score AS score,
                   e.total_score AS fullScore,
                   NULL AS passedCount, NULL AS totalCount,
                   NULL AS comment, s.submit_time AS submitTime, NULL AS gradedAt
            FROM exam_submission s
            JOIN exam_exam e ON e.exam_id = s.exam_id
            LEFT JOIN edu_course c ON c.course_id = e.course_id
            WHERE s.student_id = #{userId}
            ORDER BY s.submit_time DESC NULLS LAST, s.submission_id DESC
            """)
    List<CenterGradeVO> listExamGrades(Long userId);

    /** 实验成绩明细（当前学生；未评测的 PENDING/JUDGING 也列出） */
    @Select("""
            SELECT 'LAB' AS category, e.experiment_id AS bizId, e.title AS title,
                   c.course_name AS courseName,
                   s.status::TEXT AS status, s.score AS score,
                   e.max_score AS fullScore,
                   s.passed_count AS passedCount, s.total_count AS totalCount,
                   NULL AS comment, s.submit_time AS submitTime, NULL AS gradedAt
            FROM lab_submission s
            JOIN lab_experiment e ON e.experiment_id = s.experiment_id
            LEFT JOIN edu_course c ON c.course_id = e.course_id
            WHERE s.student_id = #{userId}
            ORDER BY s.submit_time DESC NULLS LAST, s.submission_id DESC
            """)
    List<CenterGradeVO> listLabGrades(Long userId);

    /** 已修课程数（去重，覆盖作业/考试/实验涉及的课程） */
    @Select("""
            SELECT COUNT(DISTINCT c.course_id)
            FROM (
                SELECT h.course_id AS course_id FROM hw_submission s JOIN hw_homework h ON h.homework_id = s.homework_id WHERE s.student_id = #{userId}
                UNION
                SELECT e.course_id FROM exam_submission s JOIN exam_exam e ON e.exam_id = s.exam_id WHERE s.student_id = #{userId}
                UNION
                SELECT e.course_id FROM lab_submission s JOIN lab_experiment e ON e.experiment_id = s.experiment_id WHERE s.student_id = #{userId}
            ) c
            WHERE c.course_id IS NOT NULL
            """)
    long countCourses(Long userId);
}
