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
}
