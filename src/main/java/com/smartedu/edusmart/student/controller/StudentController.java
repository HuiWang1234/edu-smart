package com.smartedu.edusmart.student.controller;

import com.smartedu.edusmart.common.dto.ApiResponse;
import com.smartedu.edusmart.common.dto.UserVO;
import com.smartedu.edusmart.common.exception.BizException;
import com.smartedu.edusmart.common.util.SessionContext;
import com.smartedu.edusmart.student.service.StudentService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.*;
import java.util.List;

import java.util.Map;

@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    @GetMapping("/home")
    public ApiResponse<Map<String, Object>> home(HttpSession session) {
        UserVO user = SessionContext.requireUser(session);
        if (!"STUDENT".equals(user.roleCode())) {
            throw new BizException(403, "仅学生可访问学生端数据");
        }
        return ApiResponse.ok(studentService.homeSummary(user));
    }

    @GetMapping("/labs")
    public ApiResponse<List<Map<String,Object>>> labs(HttpSession session) { return ApiResponse.ok(studentService.labs(student(session))); }

    @PostMapping("/labs/{id}/submit")
    public ApiResponse<Map<String,Object>> submitLab(@PathVariable Long id, @RequestBody Map<String,Object> body, HttpSession session) {
        return ApiResponse.ok(studentService.submitLab(student(session), id, body));
    }

    @PostMapping("/homeworks/{id}/submit")
    public ApiResponse<Map<String,Object>> submitHomework(@PathVariable Long id,@RequestBody Map<String,Object> body,HttpSession session){return ApiResponse.ok(studentService.submitHomework(student(session),id,body));}

    private UserVO student(HttpSession session) {
        UserVO user=SessionContext.requireUser(session);
        if(!"STUDENT".equals(user.roleCode())) throw new BizException(403,"仅学生可访问实验数据");
        return user;
    }
}
