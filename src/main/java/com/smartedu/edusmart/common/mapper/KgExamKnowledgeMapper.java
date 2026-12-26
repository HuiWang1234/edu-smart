package com.smartedu.edusmart.common.mapper;

import com.smartedu.edusmart.common.entity.KgExamKnowledge;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * kg_exam_knowledge 基础映射；业务查询与扩展方法由各角色模块自行定义
 */
@Mapper
public interface KgExamKnowledgeMapper {

    @Insert("""
            INSERT INTO kg_exam_knowledge (exam_id, knowledge_id)
            VALUES (#{examId}, #{knowledgeId})
            """)
    int insert(KgExamKnowledge entity);

    @Select("SELECT * FROM kg_exam_knowledge WHERE exam_id = #{examId} AND knowledge_id = #{knowledgeId}")
    KgExamKnowledge findById(@Param("examId") Long examId, @Param("knowledgeId") Long knowledgeId);

    @Select("SELECT * FROM kg_exam_knowledge WHERE exam_id = #{examId}")
    List<KgExamKnowledge> listByExamId(Long examId);

    @Select("SELECT * FROM kg_exam_knowledge ORDER BY exam_id DESC")
    List<KgExamKnowledge> listAll();

    @Select("SELECT COUNT(*) FROM kg_exam_knowledge")
    int count();

    @Delete("DELETE FROM kg_exam_knowledge WHERE exam_id = #{examId} AND knowledge_id = #{knowledgeId}")
    int deleteById(@Param("examId") Long examId, @Param("knowledgeId") Long knowledgeId);
}
