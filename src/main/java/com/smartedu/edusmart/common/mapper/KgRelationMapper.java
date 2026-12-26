package com.smartedu.edusmart.common.mapper;

import com.smartedu.edusmart.common.entity.KgRelation;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * kg_relation 基础映射；业务查询与扩展方法由各角色模块自行定义
 */
@Mapper
public interface KgRelationMapper {

    @Insert("""
            INSERT INTO kg_relation (course_id, source_knowledge_id, target_knowledge_id)
            VALUES (#{courseId}, #{sourceKnowledgeId}, #{targetKnowledgeId})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "relationId")
    int insert(KgRelation entity);

    @Select("SELECT * FROM kg_relation WHERE relation_id = #{relationId}")
    KgRelation findById(Long relationId);

    @Select("SELECT * FROM kg_relation ORDER BY relation_id DESC")
    List<KgRelation> listAll();

    @Select("SELECT COUNT(*) FROM kg_relation")
    int count();

    @Delete("DELETE FROM kg_relation WHERE relation_id = #{relationId}")
    int deleteById(Long relationId);
}
