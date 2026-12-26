package com.smartedu.edusmart.common.mapper;

import com.smartedu.edusmart.common.entity.QbQuestionType;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * qb_question_type 基础映射；业务查询与扩展方法由各角色模块自行定义
 */
@Mapper
public interface QbQuestionTypeMapper {

    @Insert("""
            INSERT INTO qb_question_type (course_id, type_code, type_name)
            VALUES (#{courseId}, #{typeCode}::enum_question_type_code, #{typeName})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "typeId")
    int insert(QbQuestionType entity);

    @Select("SELECT * FROM qb_question_type WHERE type_id = #{typeId}")
    QbQuestionType findById(Long typeId);

    @Select("SELECT * FROM qb_question_type ORDER BY type_id DESC")
    List<QbQuestionType> listAll();

    @Select("SELECT COUNT(*) FROM qb_question_type")
    int count();

    @Delete("DELETE FROM qb_question_type WHERE type_id = #{typeId}")
    int deleteById(Long typeId);
}
