package com.smartedu.edusmart.common.mapper;

import com.smartedu.edusmart.common.entity.HwSubmission;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * hw_submission 基础映射；业务查询与扩展方法由各角色模块自行定义
 */
@Mapper
public interface HwSubmissionMapper {

    @Insert("""
            INSERT INTO hw_submission (homework_id, student_id, content_text, file_url, file_name, score, comment, graded_by, graded_at)
            VALUES (#{homeworkId}, #{studentId}, #{contentText}, #{fileUrl}, #{fileName}, #{score}, #{comment}, #{gradedBy}, #{gradedAt})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "submissionId")
    int insert(HwSubmission entity);

    @Select("SELECT * FROM hw_submission WHERE submission_id = #{submissionId}")
    HwSubmission findById(Long submissionId);

    @Select("SELECT * FROM hw_submission ORDER BY submission_id DESC")
    List<HwSubmission> listAll();

    @Select("SELECT COUNT(*) FROM hw_submission")
    int count();

    @Delete("DELETE FROM hw_submission WHERE submission_id = #{submissionId}")
    int deleteById(Long submissionId);
}
