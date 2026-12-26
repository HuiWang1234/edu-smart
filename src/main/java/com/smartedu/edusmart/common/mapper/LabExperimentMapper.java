package com.smartedu.edusmart.common.mapper;

import com.smartedu.edusmart.common.entity.LabExperiment;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * lab_experiment 基础映射；业务查询与扩展方法由各角色模块自行定义
 */
@Mapper
public interface LabExperimentMapper {

    @Insert("""
            INSERT INTO lab_experiment (course_id, teacher_id, title, description, code_template, deadline)
            VALUES (#{courseId}, #{teacherId}, #{title}, #{description}, #{codeTemplate}, #{deadline})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "experimentId")
    int insert(LabExperiment entity);

    @Select("SELECT * FROM lab_experiment WHERE experiment_id = #{experimentId}")
    LabExperiment findById(Long experimentId);

    @Select("SELECT * FROM lab_experiment ORDER BY experiment_id DESC")
    List<LabExperiment> listAll();

    @Select("SELECT COUNT(*) FROM lab_experiment")
    int count();

    @Delete("DELETE FROM lab_experiment WHERE experiment_id = #{experimentId}")
    int deleteById(Long experimentId);
}
