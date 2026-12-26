package com.smartedu.edusmart.common.mapper;

import com.smartedu.edusmart.common.entity.ExamClass;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * exam_class 基础映射；业务查询与扩展方法由各角色模块自行定义
 */
@Mapper
public interface ExamClassMapper {

    @Insert("""
            INSERT INTO exam_class (exam_id, class_id)
            VALUES (#{examId}, #{classId})
            """)
    int insert(ExamClass entity);

    @Select("SELECT * FROM exam_class WHERE exam_id = #{examId} AND class_id = #{classId}")
    ExamClass findById(@Param("examId") Long examId, @Param("classId") Long classId);

    @Select("SELECT * FROM exam_class WHERE exam_id = #{examId}")
    List<ExamClass> listByExamId(Long examId);

    @Select("SELECT * FROM exam_class ORDER BY exam_id DESC")
    List<ExamClass> listAll();

    @Select("SELECT COUNT(*) FROM exam_class")
    int count();

    @Delete("DELETE FROM exam_class WHERE exam_id = #{examId} AND class_id = #{classId}")
    int deleteById(@Param("examId") Long examId, @Param("classId") Long classId);
}
