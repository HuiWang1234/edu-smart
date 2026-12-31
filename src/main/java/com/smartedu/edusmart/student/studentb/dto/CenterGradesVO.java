package com.smartedu.edusmart.student.studentb.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 个人中心「我的成绩与实验记录」聚合结果
 */
@Data
public class CenterGradesVO {
    /** 已修课程数（去重） */
    private long courseCount;
    /** 作业已提交数 */
    private long homeworkSubmitted;
    /** 作业已批改数 */
    private long homeworkGraded;
    /** 作业平均分（仅统计已批改，无则 null） */
    private BigDecimal homeworkAvg;
    /** 考试已提交数 */
    private long examSubmitted;
    /** 考试已批改数 */
    private long examGraded;
    /** 考试平均分（仅统计已批改，无则 null） */
    private BigDecimal examAvg;
    /** 实验已评测次数 */
    private long labJudged;
    /** 实验全部用例通过次数 */
    private long labAccepted;
    /** 实验平均分（仅统计已评测，无则 null） */
    private BigDecimal labAvg;
    private List<CenterGradeVO> items;
}
