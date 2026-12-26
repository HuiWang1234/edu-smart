package com.smartedu.edusmart.common.mapper;

import com.smartedu.edusmart.common.entity.LabJudgeResult;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * lab_judge_result 基础映射；业务查询与扩展方法由各角色模块自行定义
 */
@Mapper
public interface LabJudgeResultMapper {

    @Insert("""
            INSERT INTO lab_judge_result (submission_id, testcase_id, case_name, passed, actual_output, error_message)
            VALUES (#{submissionId}, #{testcaseId}, #{caseName}, #{passed}, #{actualOutput}, #{errorMessage})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "resultId")
    int insert(LabJudgeResult entity);

    @Select("SELECT * FROM lab_judge_result WHERE result_id = #{resultId}")
    LabJudgeResult findById(Long resultId);

    @Select("SELECT * FROM lab_judge_result ORDER BY result_id DESC")
    List<LabJudgeResult> listAll();

    @Select("SELECT COUNT(*) FROM lab_judge_result")
    int count();

    @Delete("DELETE FROM lab_judge_result WHERE result_id = #{resultId}")
    int deleteById(Long resultId);
}
