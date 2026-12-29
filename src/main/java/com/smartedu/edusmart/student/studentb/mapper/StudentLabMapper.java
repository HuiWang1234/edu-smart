package com.smartedu.edusmart.student.studentb.mapper;

import com.smartedu.edusmart.student.studentb.dto.*;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.util.List;

/**
 * 学生端「在线实验与评测」专用映射：我的实验列表、实验详情、测试用例、提交历史、
 * 判题结果联表查询。common 层基础 CRUD 只复用不修改。
 */
@Mapper
public interface StudentLabMapper {

    /** 我的实验列表（含截止时间、最佳状态、最佳得分、提交次数） */
    @Select("""
            SELECT e.experiment_id AS experimentId, e.course_id AS courseId,
                   c.course_name AS courseName, e.title AS title,
                   e.language::TEXT AS language, e.deadline AS deadline,
                   e.max_score AS maxScore,
                   best.last_status AS lastStatus, best.best_score AS bestScore,
                   COALESCE(cnt.submit_count, 0) AS submitCount
            FROM edu_class_student cs
            JOIN lab_experiment_class lec ON lec.class_id = cs.class_id
            JOIN lab_experiment e ON e.experiment_id = lec.experiment_id
            LEFT JOIN edu_course c ON c.course_id = e.course_id
            LEFT JOIN (
                SELECT s.experiment_id,
                       (array_agg(s.status::TEXT ORDER BY s.submission_id DESC))[1] AS last_status,
                       MAX(s.score) AS best_score
                FROM lab_submission s
                WHERE s.student_id = #{userId}
                GROUP BY s.experiment_id
            ) best ON best.experiment_id = e.experiment_id
            LEFT JOIN (
                SELECT experiment_id, COUNT(*) AS submit_count
                FROM lab_submission WHERE student_id = #{userId}
                GROUP BY experiment_id
            ) cnt ON cnt.experiment_id = e.experiment_id
            WHERE cs.user_id = #{userId}
            ORDER BY e.deadline ASC NULLS LAST, e.experiment_id ASC
            """)
    List<LabListVO> listMyExperiments(Long userId);

    /** 实验详情（含课程名） */
    @Select("""
            SELECT e.experiment_id AS experimentId, e.course_id AS courseId,
                   c.course_name AS courseName, e.title AS title,
                   e.description AS description, e.code_template AS codeTemplate,
                   e.language::TEXT AS language, e.time_limit_ms AS timeLimitMs,
                   e.memory_limit_mb AS memoryLimitMb, e.deadline AS deadline,
                   e.max_score AS maxScore
            FROM lab_experiment e
            LEFT JOIN edu_course c ON c.course_id = e.course_id
            WHERE e.experiment_id = #{experimentId}
            """)
    LabDetailVO findExperimentDetail(Long experimentId);

    /** 实验的测试用例（学生可见视图；隐藏用例由 Service 屏蔽输入/期望输出） */
    @Select("""
            SELECT t.testcase_id AS testcaseId, t.case_name AS caseName,
                   t.score AS score, t.is_hidden AS isHidden,
                   t.input_data AS inputData, t.expected_output AS expectedOutput
            FROM lab_testcase t
            WHERE t.experiment_id = #{experimentId}
            ORDER BY t.sort_order ASC, t.testcase_id ASC
            """)
    List<LabTestcaseVO> listTestcases(Long experimentId);

    /** 某次提交的判题结果明细 */
    @Select("""
            SELECT r.testcase_id AS testcaseId, r.case_name AS caseName,
                   r.passed AS passed, r.actual_output AS actualOutput,
                   r.runtime_ms AS runtimeMs, r.error_message AS errorMessage,
                   r.score AS score, t.is_hidden AS isHidden
            FROM lab_judge_result r
            LEFT JOIN lab_testcase t ON t.testcase_id = r.testcase_id
            WHERE r.submission_id = #{submissionId}
            ORDER BY t.sort_order ASC, r.result_id ASC
            """)
    List<LabJudgeResultVO> listJudgeResults(Long submissionId);

    /** 某次提交的完整评测结果 */
    @Select("""
            SELECT s.submission_id AS submissionId, s.experiment_id AS experimentId,
                   e.title AS experimentTitle, s.status::TEXT AS status,
                   s.compile_output AS compileOutput, s.score AS score,
                   s.passed_count AS passedCount, s.total_count AS totalCount,
                   s.judge_duration_ms AS judgeDurationMs,
                   s.error_message AS errorMessage, s.submit_time AS submitTime
            FROM lab_submission s
            JOIN lab_experiment e ON e.experiment_id = s.experiment_id
            WHERE s.submission_id = #{submissionId}
            """)
    LabSubmissionVO findSubmission(Long submissionId);

    /** 某学生在某实验上的历史提交（列表） */
    @Select("""
            SELECT s.submission_id AS submissionId, s.experiment_id AS experimentId,
                   s.status::TEXT AS status, s.score AS score,
                   s.passed_count AS passedCount, s.total_count AS totalCount,
                   s.submit_time AS submitTime
            FROM lab_submission s
            WHERE s.experiment_id = #{experimentId} AND s.student_id = #{userId}
            ORDER BY s.submission_id DESC
            """)
    List<LabHistoryVO> listHistory(Long experimentId, Long userId);

    /** 插入一次提交（初始状态 JUDGING） */
    @Insert("""
            INSERT INTO lab_submission (experiment_id, student_id, code_text, language, status)
            VALUES (#{experimentId}, #{studentId}, #{codeText}, #{language}::enum_language, 'JUDGING'::enum_lab_submission_status)
            """)
    @Options(useGeneratedKeys = true, keyProperty = "submissionId")
    int insertSubmission(com.smartedu.edusmart.common.entity.LabSubmission submission);

    /** 更新提交的评测结果 */
    @Update("""
            UPDATE lab_submission
            SET status = #{status}::enum_lab_submission_status,
                compile_output = #{compileOutput},
                score = #{score},
                passed_count = #{passedCount},
                total_count = #{totalCount},
                judge_duration_ms = #{judgeDurationMs},
                error_message = #{errorMessage}
            WHERE submission_id = #{submissionId}
            """)
    int updateSubmissionResult(com.smartedu.edusmart.common.entity.LabSubmission submission);

    /** 插入单条判题结果明细 */
    @Insert("""
            INSERT INTO lab_judge_result (submission_id, testcase_id, case_name, passed, actual_output, runtime_ms, error_message, score)
            VALUES (#{submissionId}, #{testcaseId}, #{caseName}, #{passed}, #{actualOutput}, #{runtimeMs}, #{errorMessage}, #{score})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "resultId")
    int insertJudgeResult(com.smartedu.edusmart.common.entity.LabJudgeResult result);
}
