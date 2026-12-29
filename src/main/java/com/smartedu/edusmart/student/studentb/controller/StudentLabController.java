package com.smartedu.edusmart.student.studentb.controller;

import com.smartedu.edusmart.common.dto.ApiResponse;
import com.smartedu.edusmart.common.dto.UserVO;
import com.smartedu.edusmart.common.util.SessionContext;
import com.smartedu.edusmart.student.studentb.dto.*;
import com.smartedu.edusmart.student.studentb.service.StudentLabService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 学生端「在线实验与评测」：实验列表、详情、提交执行、评测结果、历史提交。
 */
@RestController
@RequestMapping("/api/student/lab")
@RequiredArgsConstructor
public class StudentLabController {

    private final StudentLabService labService;

    @GetMapping("/experiments")
    public ApiResponse<List<LabListVO>> experiments(HttpSession session) {
        UserVO user = SessionContext.requireStudent(session);
        return ApiResponse.ok(labService.myExperiments(user));
    }

    @GetMapping("/experiment/{id}")
    public ApiResponse<LabDetailVO> experiment(@PathVariable Long id, HttpSession session) {
        SessionContext.requireStudent(session);
        return ApiResponse.ok(labService.experimentDetail(id));
    }

    @PostMapping("/submit")
    public ApiResponse<LabSubmissionVO> submit(@Valid @RequestBody LabSubmitRequest req, HttpSession session) {
        UserVO user = SessionContext.requireStudent(session);
        return ApiResponse.ok("评测完成", labService.submit(user, req));
    }

    @GetMapping("/submission/{id}")
    public ApiResponse<LabSubmissionVO> submission(@PathVariable Long id, HttpSession session) {
        SessionContext.requireStudent(session);
        return ApiResponse.ok(labService.findSubmission(id));
    }

    @GetMapping("/history")
    public ApiResponse<List<LabHistoryVO>> history(@RequestParam Long experimentId, HttpSession session) {
        UserVO user = SessionContext.requireStudent(session);
        return ApiResponse.ok(labService.history(experimentId, user));
    }
}
