package com.smartedu.edusmart.student.studentb.service;

import com.smartedu.edusmart.common.dto.PageResult;
import com.smartedu.edusmart.common.dto.UserVO;
import com.smartedu.edusmart.common.exception.BizException;
import com.smartedu.edusmart.student.studentb.dto.*;
import com.smartedu.edusmart.student.studentb.mapper.StudentKgMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 学生端「知识图谱查看」业务：课程图谱列表、章节树、知识点、图谱节点边、搜索与详情。
 */
@Service
@RequiredArgsConstructor
public class StudentKgService {

    private final StudentKgMapper kgMapper;

    /** 我的课程图谱列表 */
    public List<KgCourseVO> myCourses(UserVO user) {
        return kgMapper.listCourses(user.userId());
    }

    /** 某课程章节树（parentId 组织层级） */
    public List<KgChapterVO> chapters(Long courseId) {
        List<KgChapterVO> all = kgMapper.listChapters(courseId);
        Map<Long, KgChapterVO> byId = new HashMap<>();
        for (KgChapterVO ch : all) {
            byId.put(ch.getChapterId(), ch);
        }
        List<KgChapterVO> roots = new java.util.ArrayList<>();
        for (KgChapterVO ch : all) {
            if (ch.getParentId() != null && byId.containsKey(ch.getParentId())) {
                byId.get(ch.getParentId()).getChildren().add(ch);
            } else {
                roots.add(ch);
            }
        }
        return roots;
    }

    /** 某课程/章节知识点列表 */
    public List<KgKnowledgeVO> knowledge(Long courseId, Long chapterId) {
        if (chapterId != null) {
            return kgMapper.listKnowledgeByChapter(chapterId);
        }
        return kgMapper.listKnowledge(courseId);
    }

    /** 某课程图谱（节点 + 边） */
    public KgGraphVO graph(Long courseId) {
        KgGraphVO vo = new KgGraphVO();
        vo.setCourseId(courseId);
        vo.setNodes(kgMapper.listGraphNodes(courseId));
        vo.setEdges(kgMapper.listGraphEdges(courseId));
        return vo;
    }

    /** 知识点详情（含关联知识点） */
    public KgKnowledgeDetailVO knowledgeDetail(Long knowledgeId) {
        KgKnowledgeDetailVO detail = kgMapper.findKnowledgeDetail(knowledgeId);
        if (detail == null) {
            throw new BizException(404, "知识点不存在");
        }
        detail.setRelated(kgMapper.listRelatedKnowledge(knowledgeId));
        return detail;
    }

    /** 按名称/描述搜索知识点 */
    public PageResult<KgKnowledgeVO> search(Long courseId, String kw, int page, int size) {
        String k = kw == null ? "" : kw.trim();
        if (k.isEmpty()) {
            throw new BizException(400, "请输入搜索关键词");
        }
        int p = Math.max(page, 1);
        int s = Math.min(Math.max(size, 1), 100);
        long total = kgMapper.countSearchKnowledge(courseId, k);
        List<KgKnowledgeVO> items = kgMapper.searchKnowledge(courseId, k, (p - 1) * s, s);
        return PageResult.of(items, total, p, s);
    }

    /** 作业所涉知识点 */
    public List<KgKnowledgeVO> homeworkKnowledge(Long homeworkId) {
        return kgMapper.listKnowledgeByHomework(homeworkId);
    }

    /** 实验所涉知识点 */
    public List<KgKnowledgeVO> experimentKnowledge(Long experimentId) {
        return kgMapper.listKnowledgeByExperiment(experimentId);
    }
}
