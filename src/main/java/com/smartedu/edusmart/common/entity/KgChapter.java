package com.smartedu.edusmart.common.entity;

import lombok.Data;
/**
 * kg_chapter（表 kg_chapter）
 */
@Data
public class KgChapter {
    private Long chapterId;
    private Long courseId;
    private Integer chapterNo;
    private String chapterName;
    private String description;
    private Long parentId;
}
