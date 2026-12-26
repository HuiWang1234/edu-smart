package com.smartedu.edusmart.common.mapper;

import com.smartedu.edusmart.common.entity.KgQuestionKnowledge;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * kg_question_knowledge 基础映射；业务查询与扩展方法由各角色模块自行定义
 */
@Mapper
public interface KgQuestionKnowledgeMapper {

    @Insert("""
            INSERT INTO kg_question_knowledge (question_id, knowledge_id)
            VALUES (#{questionId}, #{knowledgeId})
            """)
    int insert(KgQuestionKnowledge entity);

    @Select("SELECT * FROM kg_question_knowledge WHERE question_id = #{questionId} AND knowledge_id = #{knowledgeId}")
    KgQuestionKnowledge findById(@Param("questionId") Long questionId, @Param("knowledgeId") Long knowledgeId);

    @Select("SELECT * FROM kg_question_knowledge WHERE question_id = #{questionId}")
    List<KgQuestionKnowledge> listByQuestionId(Long questionId);

    @Select("SELECT * FROM kg_question_knowledge ORDER BY question_id DESC")
    List<KgQuestionKnowledge> listAll();

    @Select("SELECT COUNT(*) FROM kg_question_knowledge")
    int count();

    @Delete("DELETE FROM kg_question_knowledge WHERE question_id = #{questionId} AND knowledge_id = #{knowledgeId}")
    int deleteById(@Param("questionId") Long questionId, @Param("knowledgeId") Long knowledgeId);
}
