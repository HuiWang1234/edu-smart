package com.smartedu.edusmart.common.mapper;

import com.smartedu.edusmart.common.entity.QbQuestion;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * qb_question 基础映射；业务查询与扩展方法由各角色模块自行定义
 */
@Mapper
public interface QbQuestionMapper {

    @Insert("""
            INSERT INTO qb_question (course_id, type_id, teacher_id, stem, options_json, answer, analysis)
            VALUES (#{courseId}, #{typeId}, #{teacherId}, #{stem}, CAST(#{optionsJson} AS JSONB), #{answer}, #{analysis})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "questionId")
    int insert(QbQuestion entity);

    @Select("SELECT * FROM qb_question WHERE question_id = #{questionId}")
    QbQuestion findById(Long questionId);

    @Select("SELECT * FROM qb_question ORDER BY question_id DESC")
    List<QbQuestion> listAll();

    @Select("SELECT COUNT(*) FROM qb_question")
    int count();

    @Delete("DELETE FROM qb_question WHERE question_id = #{questionId}")
    int deleteById(Long questionId);
}
