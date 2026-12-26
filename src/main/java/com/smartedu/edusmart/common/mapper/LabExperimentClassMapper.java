package com.smartedu.edusmart.common.mapper;

import com.smartedu.edusmart.common.entity.LabExperimentClass;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * lab_experiment_class 基础映射；业务查询与扩展方法由各角色模块自行定义
 */
@Mapper
public interface LabExperimentClassMapper {

    @Insert("""
            INSERT INTO lab_experiment_class (experiment_id, class_id)
            VALUES (#{experimentId}, #{classId})
            """)
    int insert(LabExperimentClass entity);

    @Select("SELECT * FROM lab_experiment_class WHERE experiment_id = #{experimentId} AND class_id = #{classId}")
    LabExperimentClass findById(@Param("experimentId") Long experimentId, @Param("classId") Long classId);

    @Select("SELECT * FROM lab_experiment_class WHERE experiment_id = #{experimentId}")
    List<LabExperimentClass> listByExperimentId(Long experimentId);

    @Select("SELECT * FROM lab_experiment_class ORDER BY experiment_id DESC")
    List<LabExperimentClass> listAll();

    @Select("SELECT COUNT(*) FROM lab_experiment_class")
    int count();

    @Delete("DELETE FROM lab_experiment_class WHERE experiment_id = #{experimentId} AND class_id = #{classId}")
    int deleteById(@Param("experimentId") Long experimentId, @Param("classId") Long classId);
}
