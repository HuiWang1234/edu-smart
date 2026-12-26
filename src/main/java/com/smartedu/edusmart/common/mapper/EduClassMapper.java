package com.smartedu.edusmart.common.mapper;

import com.smartedu.edusmart.common.entity.EduClass;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * edu_class 基础映射；业务查询与扩展方法由各角色模块自行定义
 */
@Mapper
public interface EduClassMapper {

    @Insert("""
            INSERT INTO edu_class (class_name, grade, major, head_teacher_id, founded_at)
            VALUES (#{className}, #{grade}, #{major}, #{headTeacherId}, #{foundedAt})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "classId")
    int insert(EduClass entity);

    @Select("SELECT * FROM edu_class WHERE class_id = #{classId}")
    EduClass findById(Long classId);

    @Select("SELECT * FROM edu_class ORDER BY class_id DESC")
    List<EduClass> listAll();

    @Select("SELECT COUNT(*) FROM edu_class")
    int count();

    @Delete("DELETE FROM edu_class WHERE class_id = #{classId}")
    int deleteById(Long classId);
}
