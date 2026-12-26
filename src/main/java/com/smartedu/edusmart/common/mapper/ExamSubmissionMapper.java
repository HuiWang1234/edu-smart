package com.smartedu.edusmart.common.mapper;

import com.smartedu.edusmart.common.entity.ExamSubmission;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * exam_submission 基础映射；业务查询与扩展方法由各角色模块自行定义
 */
@Mapper
public interface ExamSubmissionMapper {

    @Insert("""
            INSERT INTO exam_submission (exam_id, student_id, submit_time, total_score, objective_score)
            VALUES (#{examId}, #{studentId}, #{submitTime}, #{totalScore}, #{objectiveScore})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "submissionId")
    int insert(ExamSubmission entity);

    @Select("SELECT * FROM exam_submission WHERE submission_id = #{submissionId}")
    ExamSubmission findById(Long submissionId);

    @Select("SELECT * FROM exam_submission ORDER BY submission_id DESC")
    List<ExamSubmission> listAll();

    @Select("SELECT COUNT(*) FROM exam_submission")
    int count();

    @Delete("DELETE FROM exam_submission WHERE submission_id = #{submissionId}")
    int deleteById(Long submissionId);
}
