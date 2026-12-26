package com.smartedu.edusmart.common.mapper;

import com.smartedu.edusmart.common.entity.EduClassStudent;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * edu_class_student 基础映射；业务查询与扩展方法由各角色模块自行定义
 */
@Mapper
public interface EduClassStudentMapper {

    @Insert("""
            INSERT INTO edu_class_student (class_id, user_id)
            VALUES (#{classId}, #{userId})
            """)
    int insert(EduClassStudent entity);

    @Select("SELECT * FROM edu_class_student WHERE class_id = #{classId} AND user_id = #{userId}")
    EduClassStudent findById(@Param("classId") Long classId, @Param("userId") Long userId);

    @Select("SELECT * FROM edu_class_student WHERE class_id = #{classId}")
    List<EduClassStudent> listByClassId(Long classId);

    @Select("SELECT * FROM edu_class_student ORDER BY class_id DESC")
    List<EduClassStudent> listAll();

    @Select("SELECT COUNT(*) FROM edu_class_student")
    int count();

    @Delete("DELETE FROM edu_class_student WHERE class_id = #{classId} AND user_id = #{userId}")
    int deleteById(@Param("classId") Long classId, @Param("userId") Long userId);
}
