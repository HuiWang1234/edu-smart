package com.smartedu.edusmart.student.studentb.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/** 章节（含子章节，构成章节树） */
@Data
public class KgChapterVO {
    private Long chapterId;
    private Long courseId;
    private Integer chapterNo;
    private String chapterName;
    private String description;
    private Long parentId;
    private Integer knowledgeCount;
    private List<KgChapterVO> children = new ArrayList<>();
}
