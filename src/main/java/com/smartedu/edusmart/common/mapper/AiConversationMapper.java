package com.smartedu.edusmart.common.mapper;

import com.smartedu.edusmart.common.entity.AiConversation;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * ai_conversation 基础映射；业务查询与扩展方法由各角色模块自行定义
 */
@Mapper
public interface AiConversationMapper {

    @Insert("""
            INSERT INTO ai_conversation (user_id, course_id, homework_id, question_id)
            VALUES (#{userId}, #{courseId}, #{homeworkId}, #{questionId})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "conversationId")
    int insert(AiConversation entity);

    @Select("SELECT * FROM ai_conversation WHERE conversation_id = #{conversationId}")
    AiConversation findById(Long conversationId);

    @Select("SELECT * FROM ai_conversation ORDER BY conversation_id DESC")
    List<AiConversation> listAll();

    @Select("SELECT COUNT(*) FROM ai_conversation")
    int count();

    @Delete("DELETE FROM ai_conversation WHERE conversation_id = #{conversationId}")
    int deleteById(Long conversationId);
}
