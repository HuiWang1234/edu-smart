package com.smartedu.edusmart.student.studentb.mapper;

import com.smartedu.edusmart.student.studentb.dto.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 学生端「知识图谱查看」专用映射：课程图谱列表、章节树、知识点、图谱节点边、搜索、
 * 作业/实验所涉知识点联表查询。common 层基础 CRUD 只复用不修改。
 */
@Mapper
public interface StudentKgMapper {

    /** 当前学生所属班级关联的课程（含图谱规模统计） */
    @Select("""
            SELECT c.course_id AS courseId, c.course_code AS courseCode,
                   c.course_name AS courseName, t.real_name AS teacherName,
                   (SELECT COUNT(*) FROM kg_chapter ch WHERE ch.course_id = c.course_id) AS chapterCount,
                   (SELECT COUNT(*) FROM kg_knowledge k WHERE k.course_id = c.course_id) AS knowledgeCount
            FROM edu_class_student cs
            JOIN edu_course_class cc ON cc.class_id = cs.class_id
            JOIN edu_course c ON c.course_id = cc.course_id
            LEFT JOIN sys_user t ON t.user_id = c.teacher_id
            WHERE cs.user_id = #{userId}
            ORDER BY c.course_id ASC
            """)
    List<KgCourseVO> listCourses(Long userId);

    /** 某课程全部章节（含子章节，parentId 组织层级） */
    @Select("""
            SELECT ch.chapter_id AS chapterId, ch.course_id AS courseId,
                   ch.chapter_no AS chapterNo, ch.chapter_name AS chapterName,
                   ch.description AS description, ch.parent_id AS parentId,
                   (SELECT COUNT(*) FROM kg_knowledge k WHERE k.chapter_id = ch.chapter_id) AS knowledgeCount
            FROM kg_chapter ch
            WHERE ch.course_id = #{courseId}
            ORDER BY ch.chapter_no ASC, ch.chapter_id ASC
            """)
    List<KgChapterVO> listChapters(Long courseId);

    /** 某课程全部知识点（按章节分组，章节名一并查出） */
    @Select("""
            SELECT k.knowledge_id AS knowledgeId, k.course_id AS courseId,
                   k.chapter_id AS chapterId, ch.chapter_name AS chapterName,
                   k.name AS name, k.description AS description,
                   k.difficulty::TEXT AS difficulty, k.sort_order AS sortOrder
            FROM kg_knowledge k
            LEFT JOIN kg_chapter ch ON ch.chapter_id = k.chapter_id
            WHERE k.course_id = #{courseId}
            ORDER BY ch.chapter_no ASC, k.sort_order ASC, k.knowledge_id ASC
            """)
    List<KgKnowledgeVO> listKnowledge(Long courseId);

    /** 某章节下的知识点 */
    @Select("""
            SELECT k.knowledge_id AS knowledgeId, k.course_id AS courseId,
                   k.chapter_id AS chapterId, ch.chapter_name AS chapterName,
                   k.name AS name, k.description AS description,
                   k.difficulty::TEXT AS difficulty, k.sort_order AS sortOrder
            FROM kg_knowledge k
            LEFT JOIN kg_chapter ch ON ch.chapter_id = k.chapter_id
            WHERE k.chapter_id = #{chapterId}
            ORDER BY k.sort_order ASC, k.knowledge_id ASC
            """)
    List<KgKnowledgeVO> listKnowledgeByChapter(Long chapterId);

    /** 某课程图谱节点（全部知识点） */
    @Select("""
            SELECT k.knowledge_id AS knowledgeId, k.chapter_id AS chapterId,
                   ch.chapter_name AS chapterName,
                   k.name AS name, k.difficulty::TEXT AS difficulty
            FROM kg_knowledge k
            LEFT JOIN kg_chapter ch ON ch.chapter_id = k.chapter_id
            WHERE k.course_id = #{courseId}
            ORDER BY ch.chapter_no ASC, k.sort_order ASC, k.knowledge_id ASC
            """)
    List<KgGraphNodeVO> listGraphNodes(Long courseId);

    /** 某课程图谱边（知识点间关系） */
    @Select("""
            SELECT r.source_knowledge_id AS sourceKnowledgeId,
                   r.target_knowledge_id AS targetKnowledgeId,
                   r.relation_type::TEXT AS relationType
            FROM kg_relation r
            WHERE r.course_id = #{courseId}
            ORDER BY r.relation_id ASC
            """)
    List<KgGraphEdgeVO> listGraphEdges(Long courseId);

    /** 知识点详情（含课程/章节名） */
    @Select("""
            SELECT k.knowledge_id AS knowledgeId, k.course_id AS courseId,
                   c.course_name AS courseName, k.chapter_id AS chapterId,
                   ch.chapter_name AS chapterName, k.name AS name,
                   k.description AS description, k.difficulty::TEXT AS difficulty,
                   k.sort_order AS sortOrder
            FROM kg_knowledge k
            LEFT JOIN kg_chapter ch ON ch.chapter_id = k.chapter_id
            LEFT JOIN edu_course c ON c.course_id = k.course_id
            WHERE k.knowledge_id = #{knowledgeId}
            """)
    KgKnowledgeDetailVO findKnowledgeDetail(Long knowledgeId);

    /** 与某知识点直接关联的其他知识点（双向，含关系类型与方向） */
    @Select("""
            SELECT k.knowledge_id AS knowledgeId, k.name AS name,
                   r.relation_type::TEXT AS relationType, 'OUT' AS direction
            FROM kg_relation r
            JOIN kg_knowledge k ON k.knowledge_id = r.target_knowledge_id
            WHERE r.source_knowledge_id = #{knowledgeId}
            UNION ALL
            SELECT k.knowledge_id AS knowledgeId, k.name AS name,
                   r.relation_type::TEXT AS relationType, 'IN' AS direction
            FROM kg_relation r
            JOIN kg_knowledge k ON k.knowledge_id = r.source_knowledge_id
            WHERE r.target_knowledge_id = #{knowledgeId}
            ORDER BY knowledgeId ASC
            """)
    List<KgRelatedKnowledgeVO> listRelatedKnowledge(Long knowledgeId);

    /** 按名称/描述搜索某课程下的知识点 */
    @Select("""
            <script>
            SELECT k.knowledge_id AS knowledgeId, k.course_id AS courseId,
                   k.chapter_id AS chapterId, ch.chapter_name AS chapterName,
                   k.name AS name, k.description AS description,
                   k.difficulty::TEXT AS difficulty, k.sort_order AS sortOrder
            FROM kg_knowledge k
            LEFT JOIN kg_chapter ch ON ch.chapter_id = k.chapter_id
            WHERE k.course_id = #{courseId}
              AND (k.name ILIKE CONCAT('%', #{kw}, '%')
                   OR COALESCE(k.description, '') ILIKE CONCAT('%', #{kw}, '%'))
            ORDER BY ch.chapter_no ASC, k.sort_order ASC, k.knowledge_id ASC
            LIMIT #{size} OFFSET #{offset}
            </script>
            """)
    List<KgKnowledgeVO> searchKnowledge(@Param("courseId") Long courseId,
                                        @Param("kw") String kw,
                                        @Param("offset") int offset,
                                        @Param("size") int size);

    @Select("""
            <script>
            SELECT COUNT(*) FROM kg_knowledge k
            WHERE k.course_id = #{courseId}
              AND (k.name ILIKE CONCAT('%', #{kw}, '%')
                   OR COALESCE(k.description, '') ILIKE CONCAT('%', #{kw}, '%'))
            </script>
            """)
    long countSearchKnowledge(@Param("courseId") Long courseId, @Param("kw") String kw);

    /** 作业所涉知识点（供作业查看页展示） */
    @Select("""
            SELECT k.knowledge_id AS knowledgeId, k.course_id AS courseId,
                   k.chapter_id AS chapterId, ch.chapter_name AS chapterName,
                   k.name AS name, k.description AS description,
                   k.difficulty::TEXT AS difficulty, k.sort_order AS sortOrder
            FROM kg_homework_knowledge hk
            JOIN kg_knowledge k ON k.knowledge_id = hk.knowledge_id
            LEFT JOIN kg_chapter ch ON ch.chapter_id = k.chapter_id
            WHERE hk.homework_id = #{homeworkId}
            ORDER BY ch.chapter_no ASC, k.sort_order ASC, k.knowledge_id ASC
            """)
    List<KgKnowledgeVO> listKnowledgeByHomework(Long homeworkId);

    /** 实验所涉知识点（供实验查看页展示） */
    @Select("""
            SELECT k.knowledge_id AS knowledgeId, k.course_id AS courseId,
                   k.chapter_id AS chapterId, ch.chapter_name AS chapterName,
                   k.name AS name, k.description AS description,
                   k.difficulty::TEXT AS difficulty, k.sort_order AS sortOrder
            FROM kg_experiment_knowledge ek
            JOIN kg_knowledge k ON k.knowledge_id = ek.knowledge_id
            LEFT JOIN kg_chapter ch ON ch.chapter_id = k.chapter_id
            WHERE ek.experiment_id = #{experimentId}
            ORDER BY ch.chapter_no ASC, k.sort_order ASC, k.knowledge_id ASC
            """)
    List<KgKnowledgeVO> listKnowledgeByExperiment(Long experimentId);
}
