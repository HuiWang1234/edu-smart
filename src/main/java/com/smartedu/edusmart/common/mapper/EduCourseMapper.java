package com.smartedu.edusmart.common.mapper;

import com.smartedu.edusmart.common.entity.EduCourse;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * edu_course 基础映射；业务查询与扩展方法由各角色模块自行定义
 */
@Mapper
public interface EduCourseMapper {

    @Insert("""
            INSERT INTO edu_course (course_code, course_name, teacher_id, outline, description_html, cover_url)
            VALUES (#{courseCode}, #{courseName}, #{teacherId}, #{outline}, #{descriptionHtml}, #{coverUrl})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "courseId")
    int insert(EduCourse entity);

    @Select("SELECT * FROM edu_course WHERE course_id = #{courseId}")
    EduCourse findById(Long courseId);

    @Select("SELECT * FROM edu_course ORDER BY course_id DESC")
    List<EduCourse> listAll();

    @Select("SELECT COUNT(*) FROM edu_course")
    int count();

    @Delete("DELETE FROM edu_course WHERE course_id = #{courseId}")
    int deleteById(Long courseId);
}
