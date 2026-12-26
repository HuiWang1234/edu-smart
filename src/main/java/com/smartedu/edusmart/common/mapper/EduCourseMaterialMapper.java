package com.smartedu.edusmart.common.mapper;

import com.smartedu.edusmart.common.entity.EduCourseMaterial;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * edu_course_material 基础映射；业务查询与扩展方法由各角色模块自行定义
 */
@Mapper
public interface EduCourseMaterialMapper {

    @Insert("""
            INSERT INTO edu_course_material (course_id, title, file_url, file_name, uploaded_by)
            VALUES (#{courseId}, #{title}, #{fileUrl}, #{fileName}, #{uploadedBy})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "materialId")
    int insert(EduCourseMaterial entity);

    @Select("SELECT * FROM edu_course_material WHERE material_id = #{materialId}")
    EduCourseMaterial findById(Long materialId);

    @Select("SELECT * FROM edu_course_material ORDER BY material_id DESC")
    List<EduCourseMaterial> listAll();

    @Select("SELECT COUNT(*) FROM edu_course_material")
    int count();

    @Delete("DELETE FROM edu_course_material WHERE material_id = #{materialId}")
    int deleteById(Long materialId);
}
