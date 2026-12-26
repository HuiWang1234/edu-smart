package com.smartedu.edusmart.common.mapper;

import com.smartedu.edusmart.common.entity.KgExperimentKnowledge;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * kg_experiment_knowledge 基础映射；业务查询与扩展方法由各角色模块自行定义
 */
@Mapper
public interface KgExperimentKnowledgeMapper {

    @Insert("""
            INSERT INTO kg_experiment_knowledge (experiment_id, knowledge_id)
            VALUES (#{experimentId}, #{knowledgeId})
            """)
    int insert(KgExperimentKnowledge entity);

    @Select("SELECT * FROM kg_experiment_knowledge WHERE experiment_id = #{experimentId} AND knowledge_id = #{knowledgeId}")
    KgExperimentKnowledge findById(@Param("experimentId") Long experimentId, @Param("knowledgeId") Long knowledgeId);

    @Select("SELECT * FROM kg_experiment_knowledge WHERE experiment_id = #{experimentId}")
    List<KgExperimentKnowledge> listByExperimentId(Long experimentId);

    @Select("SELECT * FROM kg_experiment_knowledge ORDER BY experiment_id DESC")
    List<KgExperimentKnowledge> listAll();

    @Select("SELECT COUNT(*) FROM kg_experiment_knowledge")
    int count();

    @Delete("DELETE FROM kg_experiment_knowledge WHERE experiment_id = #{experimentId} AND knowledge_id = #{knowledgeId}")
    int deleteById(@Param("experimentId") Long experimentId, @Param("knowledgeId") Long knowledgeId);
}
