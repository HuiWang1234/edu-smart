package com.smartedu.edusmart.common.mapper;

import com.smartedu.edusmart.common.entity.LabJudgeService;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * lab_judge_service 基础映射；业务查询与扩展方法由各角色模块自行定义
 */
@Mapper
public interface LabJudgeServiceMapper {

    @Insert("""
            INSERT INTO lab_judge_service (service_name, endpoint)
            VALUES (#{serviceName}, #{endpoint})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "serviceId")
    int insert(LabJudgeService entity);

    @Select("SELECT * FROM lab_judge_service WHERE service_id = #{serviceId}")
    LabJudgeService findById(Long serviceId);

    @Select("SELECT * FROM lab_judge_service ORDER BY service_id DESC")
    List<LabJudgeService> listAll();

    @Select("SELECT COUNT(*) FROM lab_judge_service")
    int count();

    @Delete("DELETE FROM lab_judge_service WHERE service_id = #{serviceId}")
    int deleteById(Long serviceId);
}
