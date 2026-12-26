package com.smartedu.edusmart.common.entity;

import lombok.Data;
import java.time.OffsetDateTime;

/**
 * ai_message（表 ai_message）
 */
@Data
public class AiMessage {
    private Long messageId;
    private Long conversationId;
    private String role;
    private String content;
    private OffsetDateTime createdAt;
}
