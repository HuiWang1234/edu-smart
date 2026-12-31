package com.smartedu.edusmart.student.studentb.dto;

import lombok.Data;

import java.util.List;

/** 课程知识图谱（节点 + 边，用于前端可视化） */
@Data
public class KgGraphVO {
    private Long courseId;
    private String courseName;
    private List<KgGraphNodeVO> nodes;
    private List<KgGraphEdgeVO> edges;
}
