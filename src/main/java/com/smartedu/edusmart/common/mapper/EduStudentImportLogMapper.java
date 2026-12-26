package com.smartedu.edusmart.common.mapper;

import com.smartedu.edusmart.common.entity.EduStudentImportLog;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * edu_student_import_log 基础映射；业务查询与扩展方法由各角色模块自行定义
 */
@Mapper
public interface EduStudentImportLogMapper {

    @Insert("""
            INSERT INTO edu_student_import_log (batch_no, course_id, class_id, row_no, student_no, real_name, result, fail_reason)
            VALUES (#{batchNo}, #{courseId}, #{classId}, #{rowNo}, #{studentNo}, #{realName}, #{result}::enum_import_result, #{failReason})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "logId")
    int insert(EduStudentImportLog entity);

    @Select("SELECT * FROM edu_student_import_log WHERE log_id = #{logId}")
    EduStudentImportLog findById(Long logId);

    @Select("SELECT * FROM edu_student_import_log ORDER BY log_id DESC")
    List<EduStudentImportLog> listAll();

    @Select("SELECT COUNT(*) FROM edu_student_import_log")
    int count();

    @Delete("DELETE FROM edu_student_import_log WHERE log_id = #{logId}")
    int deleteById(Long logId);
}
