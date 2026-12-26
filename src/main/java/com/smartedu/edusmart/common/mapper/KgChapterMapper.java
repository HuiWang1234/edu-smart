package com.smartedu.edusmart.common.mapper;

import com.smartedu.edusmart.common.entity.KgChapter;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * kg_chapter 基础映射；业务查询与扩展方法由各角色模块自行定义
 */
@Mapper
public interface KgChapterMapper {

    @Insert("""
            INSERT INTO kg_chapter (course_id, chapter_no, chapter_name, description, parent_id)
            VALUES (#{courseId}, #{chapterNo}, #{chapterName}, #{description}, #{parentId})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "chapterId")
    int insert(KgChapter entity);

    @Select("SELECT * FROM kg_chapter WHERE chapter_id = #{chapterId}")
    KgChapter findById(Long chapterId);

    @Select("SELECT * FROM kg_chapter ORDER BY chapter_id DESC")
    List<KgChapter> listAll();

    @Select("SELECT COUNT(*) FROM kg_chapter")
    int count();

    @Delete("DELETE FROM kg_chapter WHERE chapter_id = #{chapterId}")
    int deleteById(Long chapterId);
}
