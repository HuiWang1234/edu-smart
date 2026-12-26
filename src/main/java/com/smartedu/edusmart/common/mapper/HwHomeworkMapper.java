package com.smartedu.edusmart.common.mapper;

import com.smartedu.edusmart.common.entity.HwHomework;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * hw_homework 基础映射；业务查询与扩展方法由各角色模块自行定义
 */
@Mapper
public interface HwHomeworkMapper {

    @Insert("""
            INSERT INTO hw_homework (course_id, class_id, teacher_id, title, requirement, attachment_url, attachment_name, deadline)
            VALUES (#{courseId}, #{classId}, #{teacherId}, #{title}, #{requirement}, #{attachmentUrl}, #{attachmentName}, #{deadline})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "homeworkId")
    int insert(HwHomework entity);

    @Select("SELECT * FROM hw_homework WHERE homework_id = #{homeworkId}")
    HwHomework findById(Long homeworkId);

    @Select("SELECT * FROM hw_homework ORDER BY homework_id DESC")
    List<HwHomework> listAll();

    @Select("SELECT COUNT(*) FROM hw_homework")
    int count();

    @Delete("DELETE FROM hw_homework WHERE homework_id = #{homeworkId}")
    int deleteById(Long homeworkId);
}
