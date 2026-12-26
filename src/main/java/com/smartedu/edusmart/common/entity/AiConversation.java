package com.smartedu.edusmart.common.entity;

import lombok.Data;
import java.time.OffsetDateTime;

/**
 * AI 会话；自动弹出的作业题目解析即一条 HOMEWORK_QUESTION 会话的首条助手消息，追问沿用同一会话（表 ai_conversation）
 */
@Data
public class AiConversation {
    private Long conversationId;
    private Long userId;
    private Long courseId;
    private Long homeworkId;
    private Long questionId;
    private String sourceType;
    private String title;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
