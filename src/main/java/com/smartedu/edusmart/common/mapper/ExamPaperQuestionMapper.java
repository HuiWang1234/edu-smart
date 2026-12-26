package com.smartedu.edusmart.common.mapper;

import com.smartedu.edusmart.common.entity.ExamPaperQuestion;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * exam_paper_question 基础映射；业务查询与扩展方法由各角色模块自行定义
 */
@Mapper
public interface ExamPaperQuestionMapper {

    @Insert("""
            INSERT INTO exam_paper_question (exam_id, question_id)
            VALUES (#{examId}, #{questionId})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ExamPaperQuestion entity);

    @Select("SELECT * FROM exam_paper_question WHERE id = #{id}")
    ExamPaperQuestion findById(Long id);

    @Select("SELECT * FROM exam_paper_question ORDER BY id DESC")
    List<ExamPaperQuestion> listAll();

    @Select("SELECT COUNT(*) FROM exam_paper_question")
    int count();

    @Delete("DELETE FROM exam_paper_question WHERE id = #{id}")
    int deleteById(Long id);
}
