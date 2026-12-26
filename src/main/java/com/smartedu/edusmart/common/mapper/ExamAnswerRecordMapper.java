package com.smartedu.edusmart.common.mapper;

import com.smartedu.edusmart.common.entity.ExamAnswerRecord;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * exam_answer_record 基础映射；业务查询与扩展方法由各角色模块自行定义
 */
@Mapper
public interface ExamAnswerRecordMapper {

    @Insert("""
            INSERT INTO exam_answer_record (submission_id, question_id, student_answer, is_correct, score)
            VALUES (#{submissionId}, #{questionId}, #{studentAnswer}, #{isCorrect}, #{score})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "answerId")
    int insert(ExamAnswerRecord entity);

    @Select("SELECT * FROM exam_answer_record WHERE answer_id = #{answerId}")
    ExamAnswerRecord findById(Long answerId);

    @Select("SELECT * FROM exam_answer_record ORDER BY answer_id DESC")
    List<ExamAnswerRecord> listAll();

    @Select("SELECT COUNT(*) FROM exam_answer_record")
    int count();

    @Delete("DELETE FROM exam_answer_record WHERE answer_id = #{answerId}")
    int deleteById(Long answerId);
}
