package com.smartedu.edusmart.teacher.controller;

import com.smartedu.edusmart.common.dto.ApiResponse;
import com.smartedu.edusmart.common.dto.UserVO;
import com.smartedu.edusmart.common.exception.BizException;
import com.smartedu.edusmart.common.util.SessionContext;
import com.smartedu.edusmart.teacher.service.TeacherService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.*;
import java.util.List;

import java.util.Map;

@RestController
@RequestMapping("/api/teacher")
@RequiredArgsConstructor
public class TeacherController {

    private final TeacherService teacherService;

    @GetMapping("/home")
    public ApiResponse<Map<String, Object>> home(HttpSession session) {
        UserVO user = SessionContext.requireUser(session);
        if (!"TEACHER".equals(user.roleCode())) {
            throw new BizException(403, "仅教师可访问教师端数据");
        }
        return ApiResponse.ok(teacherService.homeSummary(user));
    }

    @GetMapping("/workspace")
    public ApiResponse<Map<String,Object>> workspace(HttpSession session) {
        UserVO user = teacher(session); return ApiResponse.ok(teacherService.workspace(user));
    }

    @GetMapping("/exams")
    public ApiResponse<List<Map<String,Object>>> exams(@RequestParam(required=false) Long courseId,
            @RequestParam(required=false) String status, HttpSession session) {
        return ApiResponse.ok(teacherService.exams(teacher(session), courseId, status));
    }

    @PostMapping("/exams")
    public ApiResponse<Map<String,Object>> createExam(@RequestBody Map<String,Object> body, HttpSession session) {
        return ApiResponse.ok(teacherService.createExam(teacher(session), body));
    }

    @PostMapping("/homeworks")
    public ApiResponse<Map<String,Object>> createHomework(@RequestBody Map<String,Object> body,HttpSession session){return ApiResponse.ok(teacherService.createHomework(teacher(session),body));}

    @GetMapping("/homeworks")
    public ApiResponse<List<Map<String,Object>>> homeworks(HttpSession session){return ApiResponse.ok(teacherService.homeworks(teacher(session)));}

    @GetMapping("/exams/{id}")
    public ApiResponse<Map<String,Object>> examDetail(@PathVariable Long id, HttpSession session) {
        return ApiResponse.ok(teacherService.examDetail(teacher(session), id));
    }

    @GetMapping("/labs")
    public ApiResponse<List<Map<String,Object>>> labs(HttpSession session) { return ApiResponse.ok(teacherService.labs(teacher(session))); }

    @GetMapping("/labs/{id}")
    public ApiResponse<Map<String,Object>> labDetail(@PathVariable Long id,HttpSession session){return ApiResponse.ok(teacherService.labDetail(teacher(session),id));}

    @PutMapping("/labs/{id}")
    public ApiResponse<Map<String,Object>> updateLab(@PathVariable Long id,@RequestBody Map<String,Object> body,HttpSession session){return ApiResponse.ok(teacherService.updateLab(teacher(session),id,body));}

    @GetMapping("/labs/{id}/submissions")
    public ApiResponse<List<Map<String,Object>>> labSubmissions(@PathVariable Long id, HttpSession session) { return ApiResponse.ok(teacherService.labSubmissions(teacher(session),id)); }

    @PutMapping("/labs/submissions/{id}/review")
    public ApiResponse<Map<String,Object>> reviewLab(@PathVariable Long id,@RequestBody Map<String,Object> body,HttpSession session) { return ApiResponse.ok(teacherService.reviewLab(teacher(session),id,body)); }

    @PostMapping("/labs")
    public ApiResponse<Map<String,Object>> createLab(@RequestBody Map<String,Object> body, HttpSession session) {
        return ApiResponse.ok(teacherService.createLab(teacher(session), body));
    }

    @PutMapping("/judge-services/{id}")
    public ApiResponse<Map<String,Object>> updateJudgeService(@PathVariable Long id, @RequestBody Map<String,Object> body, HttpSession session) {
        return ApiResponse.ok(teacherService.updateJudgeService(teacher(session), id, body));
    }

    @PostMapping("/judge-services")
    public ApiResponse<Map<String,Object>> createJudgeService(@RequestBody Map<String,Object> body, HttpSession session) {
        return ApiResponse.ok(teacherService.createJudgeService(teacher(session), body));
    }

    @DeleteMapping("/judge-services/{id}")
    public ApiResponse<Map<String,Object>> deleteJudgeService(@PathVariable Long id, HttpSession session) {
        return ApiResponse.ok(teacherService.deleteJudgeService(teacher(session), id));
    }

    @GetMapping("/knowledge")
    public ApiResponse<List<Map<String,Object>>> knowledge(@RequestParam Long courseId, @RequestParam(required=false) String q, HttpSession session) {
        return ApiResponse.ok(teacherService.knowledge(teacher(session), courseId, q));
    }

    @GetMapping("/knowledge/graph")
    public ApiResponse<Map<String,Object>> knowledgeGraph(@RequestParam Long courseId,HttpSession session) { return ApiResponse.ok(teacherService.knowledgeGraph(teacher(session),courseId)); }

    @GetMapping("/knowledge/links")
    public ApiResponse<List<Map<String,Object>>> knowledgeLinkTargets(@RequestParam Long courseId,@RequestParam String type,@RequestParam(required=false) Long objectId,HttpSession session) { return ApiResponse.ok(teacherService.knowledgeLinkTargets(teacher(session),courseId,type,objectId)); }

    @PutMapping("/knowledge/links")
    public ApiResponse<Map<String,Object>> saveKnowledgeLinks(@RequestBody Map<String,Object> body,HttpSession session) { return ApiResponse.ok(teacherService.saveKnowledgeLinks(teacher(session),body)); }

    @PostMapping("/chapters")
    public ApiResponse<Map<String,Object>> createChapter(@RequestBody Map<String,Object> body, HttpSession session) {
        return ApiResponse.ok(teacherService.createChapter(teacher(session), body));
    }

    @PostMapping("/knowledge")
    public ApiResponse<Map<String,Object>> createKnowledge(@RequestBody Map<String,Object> body, HttpSession session) {
        return ApiResponse.ok(teacherService.createKnowledge(teacher(session), body));
    }

    @PutMapping("/chapters/{id}")
    public ApiResponse<Map<String,Object>> updateChapter(@PathVariable Long id, @RequestBody Map<String,Object> body, HttpSession session) {
        return ApiResponse.ok(teacherService.updateChapter(teacher(session), id, body));
    }

    @PutMapping("/knowledge/{id}")
    public ApiResponse<Map<String,Object>> updateKnowledge(@PathVariable Long id, @RequestBody Map<String,Object> body, HttpSession session) {
        return ApiResponse.ok(teacherService.updateKnowledge(teacher(session), id, body));
    }

    @GetMapping("/notifications")
    public ApiResponse<List<Map<String,Object>>> notifications(HttpSession session) { return ApiResponse.ok(teacherService.notifications(teacher(session))); }

    @PutMapping("/notifications/{id}/read")
    public ApiResponse<Map<String,Object>> readNotification(@PathVariable Long id, HttpSession session) {
        teacherService.readNotification(teacher(session), id); return ApiResponse.ok(Map.of("updated", true));
    }

    private UserVO teacher(HttpSession session) {
        UserVO user = SessionContext.requireUser(session);
        if (!"TEACHER".equals(user.roleCode())) throw new BizException(403, "仅教师可访问教师端数据");
        return user;
    }
}
