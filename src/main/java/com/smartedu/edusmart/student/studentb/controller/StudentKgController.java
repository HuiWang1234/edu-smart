package com.smartedu.edusmart.student.studentb.controller;

import com.smartedu.edusmart.common.dto.ApiResponse;
import com.smartedu.edusmart.common.dto.PageResult;
import com.smartedu.edusmart.common.dto.UserVO;
import com.smartedu.edusmart.common.util.SessionContext;
import com.smartedu.edusmart.student.studentb.dto.*;
import com.smartedu.edusmart.student.studentb.service.StudentKgService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 学生端「知识图谱查看」：课程图谱列表、章节、知识点、图谱可视化、搜索与详情，
 * 以及作业/实验所涉知识点的查询接口。
 */
@RestController
@RequestMapping("/api/student/kg")
@RequiredArgsConstructor
public class StudentKgController {

    private final StudentKgService kgService;

    @GetMapping("/courses")
    public ApiResponse<List<KgCourseVO>> courses(HttpSession session) {
        UserVO user = SessionContext.requireStudent(session);
        return ApiResponse.ok(kgService.myCourses(user));
    }

    @GetMapping("/chapters")
    public ApiResponse<List<KgChapterVO>> chapters(@RequestParam Long courseId, HttpSession session) {
        SessionContext.requireStudent(session);
        return ApiResponse.ok(kgService.chapters(courseId));
    }

    @GetMapping("/knowledge")
    public ApiResponse<List<KgKnowledgeVO>> knowledge(
            @RequestParam Long courseId,
            @RequestParam(required = false) Long chapterId,
            HttpSession session) {
        SessionContext.requireStudent(session);
        return ApiResponse.ok(kgService.knowledge(courseId, chapterId));
    }

    @GetMapping("/graph")
    public ApiResponse<KgGraphVO> graph(@RequestParam Long courseId, HttpSession session) {
        SessionContext.requireStudent(session);
        return ApiResponse.ok(kgService.graph(courseId));
    }

    @GetMapping("/knowledge/{id}")
    public ApiResponse<KgKnowledgeDetailVO> knowledgeDetail(@PathVariable Long id, HttpSession session) {
        SessionContext.requireStudent(session);
        return ApiResponse.ok(kgService.knowledgeDetail(id));
    }

    @GetMapping("/search")
    public ApiResponse<PageResult<KgKnowledgeVO>> search(
            @RequestParam Long courseId,
            @RequestParam String kw,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpSession session) {
        SessionContext.requireStudent(session);
        return ApiResponse.ok(kgService.search(courseId, kw, page, size));
    }

    @GetMapping("/homework/{homeworkId}/knowledge")
    public ApiResponse<List<KgKnowledgeVO>> homeworkKnowledge(@PathVariable Long homeworkId, HttpSession session) {
        SessionContext.requireStudent(session);
        return ApiResponse.ok(kgService.homeworkKnowledge(homeworkId));
    }

    @GetMapping("/experiment/{experimentId}/knowledge")
    public ApiResponse<List<KgKnowledgeVO>> experimentKnowledge(@PathVariable Long experimentId, HttpSession session) {
        SessionContext.requireStudent(session);
        return ApiResponse.ok(kgService.experimentKnowledge(experimentId));
    }
}
