package com.smartedu.edusmart.common.mapper;

import com.smartedu.edusmart.common.entity.AiMessage;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * ai_message 基础映射；业务查询与扩展方法由各角色模块自行定义
 */
@Mapper
public interface AiMessageMapper {

    @Insert("""
            INSERT INTO ai_message (conversation_id, role, content)
            VALUES (#{conversationId}, #{role}::enum_ai_message_role, #{content})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "messageId")
    int insert(AiMessage entity);

    @Select("SELECT * FROM ai_message WHERE message_id = #{messageId}")
    AiMessage findById(Long messageId);

    @Select("SELECT * FROM ai_message ORDER BY message_id DESC")
    List<AiMessage> listAll();

    @Select("SELECT COUNT(*) FROM ai_message")
    int count();

    @Delete("DELETE FROM ai_message WHERE message_id = #{messageId}")
    int deleteById(Long messageId);
}
