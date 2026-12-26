package com.smartedu.edusmart.common.mapper;

import com.smartedu.edusmart.common.entity.ExamExam;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * exam_exam 基础映射；业务查询与扩展方法由各角色模块自行定义
 */
@Mapper
public interface ExamExamMapper {

    @Insert("""
            INSERT INTO exam_exam (course_id, teacher_id, name, duration_minutes, start_time, end_time)
            VALUES (#{courseId}, #{teacherId}, #{name}, #{durationMinutes}, #{startTime}, #{endTime})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "examId")
    int insert(ExamExam entity);

    @Select("SELECT * FROM exam_exam WHERE exam_id = #{examId}")
    ExamExam findById(Long examId);

    @Select("SELECT * FROM exam_exam ORDER BY exam_id DESC")
    List<ExamExam> listAll();

    @Select("SELECT COUNT(*) FROM exam_exam")
    int count();

    @Delete("DELETE FROM exam_exam WHERE exam_id = #{examId}")
    int deleteById(Long examId);
}
