package com.smartedu.edusmart.student.studentb.dto;

import lombok.Data;

/** 图谱节点（一个知识点） */
@Data
public class KgGraphNodeVO {
    private Long knowledgeId;
    private Long chapterId;
    private String chapterName;
    private String name;
    private String difficulty;
    /** 前置布局坐标由前端计算，此处仅提供数据字段 */
}
