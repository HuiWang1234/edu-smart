package com.smartedu.edusmart.common.mapper;

import com.smartedu.edusmart.common.entity.EduCourseClass;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * edu_course_class 基础映射；业务查询与扩展方法由各角色模块自行定义
 */
@Mapper
public interface EduCourseClassMapper {

    @Insert("""
            INSERT INTO edu_course_class (course_id, class_id)
            VALUES (#{courseId}, #{classId})
            """)
    int insert(EduCourseClass entity);

    @Select("SELECT * FROM edu_course_class WHERE course_id = #{courseId} AND class_id = #{classId}")
    EduCourseClass findById(@Param("courseId") Long courseId, @Param("classId") Long classId);

    @Select("SELECT * FROM edu_course_class WHERE course_id = #{courseId}")
    List<EduCourseClass> listByCourseId(Long courseId);

    @Select("SELECT * FROM edu_course_class ORDER BY course_id DESC")
    List<EduCourseClass> listAll();

    @Select("SELECT COUNT(*) FROM edu_course_class")
    int count();

    @Delete("DELETE FROM edu_course_class WHERE course_id = #{courseId} AND class_id = #{classId}")
    int deleteById(@Param("courseId") Long courseId, @Param("classId") Long classId);
}
