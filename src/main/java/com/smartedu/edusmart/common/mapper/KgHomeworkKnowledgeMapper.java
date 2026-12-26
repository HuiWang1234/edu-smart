package com.smartedu.edusmart.common.mapper;

import com.smartedu.edusmart.common.entity.KgHomeworkKnowledge;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * kg_homework_knowledge 基础映射；业务查询与扩展方法由各角色模块自行定义
 */
@Mapper
public interface KgHomeworkKnowledgeMapper {

    @Insert("""
            INSERT INTO kg_homework_knowledge (homework_id, knowledge_id)
            VALUES (#{homeworkId}, #{knowledgeId})
            """)
    int insert(KgHomeworkKnowledge entity);

    @Select("SELECT * FROM kg_homework_knowledge WHERE homework_id = #{homeworkId} AND knowledge_id = #{knowledgeId}")
    KgHomeworkKnowledge findById(@Param("homeworkId") Long homeworkId, @Param("knowledgeId") Long knowledgeId);

    @Select("SELECT * FROM kg_homework_knowledge WHERE homework_id = #{homeworkId}")
    List<KgHomeworkKnowledge> listByHomeworkId(Long homeworkId);

    @Select("SELECT * FROM kg_homework_knowledge ORDER BY homework_id DESC")
    List<KgHomeworkKnowledge> listAll();

    @Select("SELECT COUNT(*) FROM kg_homework_knowledge")
    int count();

    @Delete("DELETE FROM kg_homework_knowledge WHERE homework_id = #{homeworkId} AND knowledge_id = #{knowledgeId}")
    int deleteById(@Param("homeworkId") Long homeworkId, @Param("knowledgeId") Long knowledgeId);
}
