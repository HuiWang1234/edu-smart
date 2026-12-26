package com.smartedu.edusmart.common.mapper;

import com.smartedu.edusmart.common.entity.LabTestcase;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * lab_testcase 基础映射；业务查询与扩展方法由各角色模块自行定义
 */
@Mapper
public interface LabTestcaseMapper {

    @Insert("""
            INSERT INTO lab_testcase (experiment_id, case_name, expected_output)
            VALUES (#{experimentId}, #{caseName}, #{expectedOutput})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "testcaseId")
    int insert(LabTestcase entity);

    @Select("SELECT * FROM lab_testcase WHERE testcase_id = #{testcaseId}")
    LabTestcase findById(Long testcaseId);

    @Select("SELECT * FROM lab_testcase ORDER BY testcase_id DESC")
    List<LabTestcase> listAll();

    @Select("SELECT COUNT(*) FROM lab_testcase")
    int count();

    @Delete("DELETE FROM lab_testcase WHERE testcase_id = #{testcaseId}")
    int deleteById(Long testcaseId);
}
