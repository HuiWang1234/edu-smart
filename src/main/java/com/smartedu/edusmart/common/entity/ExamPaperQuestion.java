package com.smartedu.edusmart.common.entity;

import lombok.Data;
import java.math.BigDecimal;

/**
 * exam_paper_question（表 exam_paper_question）
 */
@Data
public class ExamPaperQuestion {
    private Long id;
    private Long examId;
    private Long questionId;
    private BigDecimal score;
    private Integer sortOrder;
}
