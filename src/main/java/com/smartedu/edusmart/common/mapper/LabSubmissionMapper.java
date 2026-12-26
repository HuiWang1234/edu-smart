package com.smartedu.edusmart.common.mapper;

import com.smartedu.edusmart.common.entity.LabSubmission;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * lab_submission 基础映射；业务查询与扩展方法由各角色模块自行定义
 */
@Mapper
public interface LabSubmissionMapper {

    @Insert("""
            INSERT INTO lab_submission (experiment_id, student_id, code_text, compile_output, error_message)
            VALUES (#{experimentId}, #{studentId}, #{codeText}, #{compileOutput}, #{errorMessage})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "submissionId")
    int insert(LabSubmission entity);

    @Select("SELECT * FROM lab_submission WHERE submission_id = #{submissionId}")
    LabSubmission findById(Long submissionId);

    @Select("SELECT * FROM lab_submission ORDER BY submission_id DESC")
    List<LabSubmission> listAll();

    @Select("SELECT COUNT(*) FROM lab_submission")
    int count();

    @Delete("DELETE FROM lab_submission WHERE submission_id = #{submissionId}")
    int deleteById(Long submissionId);
}
