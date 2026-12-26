package com.smartedu.edusmart.common.mapper;

import com.smartedu.edusmart.common.entity.KgKnowledge;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * kg_knowledge 基础映射；业务查询与扩展方法由各角色模块自行定义
 */
@Mapper
public interface KgKnowledgeMapper {

    @Insert("""
            INSERT INTO kg_knowledge (course_id, chapter_id, name, description)
            VALUES (#{courseId}, #{chapterId}, #{name}, #{description})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "knowledgeId")
    int insert(KgKnowledge entity);

    @Select("SELECT * FROM kg_knowledge WHERE knowledge_id = #{knowledgeId}")
    KgKnowledge findById(Long knowledgeId);

    @Select("SELECT * FROM kg_knowledge ORDER BY knowledge_id DESC")
    List<KgKnowledge> listAll();

    @Select("SELECT COUNT(*) FROM kg_knowledge")
    int count();

    @Delete("DELETE FROM kg_knowledge WHERE knowledge_id = #{knowledgeId}")
    int deleteById(Long knowledgeId);
}
