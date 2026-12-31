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
}
