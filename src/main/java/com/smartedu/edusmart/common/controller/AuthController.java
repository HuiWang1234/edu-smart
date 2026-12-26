package com.smartedu.edusmart.common.controller;

import com.smartedu.edusmart.common.dto.ApiResponse;
import com.smartedu.edusmart.common.dto.LoginRequest;
import com.smartedu.edusmart.common.dto.RegisterRequest;
import com.smartedu.edusmart.common.dto.UserVO;
import com.smartedu.edusmart.common.service.AuthService;
import com.smartedu.edusmart.common.util.SessionContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ApiResponse<UserVO> login(@RequestBody LoginRequest req, HttpServletRequest request,
                                     HttpSession session) {
        UserVO user = authService.login(req, SessionContext.clientIp(request));
        session.setAttribute(SessionContext.LOGIN_USER, user);
        return ApiResponse.ok("登录成功", user);
    }

    @PostMapping("/register")
    public ApiResponse<UserVO> register(@RequestBody RegisterRequest req) {
        UserVO user = authService.register(req);
        return ApiResponse.ok("注册成功，请等待管理员审核", user);
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(HttpSession session) {
        session.invalidate();
        return ApiResponse.ok("已退出登录", null);
    }

    @GetMapping("/me")
    public ApiResponse<UserVO> me(HttpSession session) {
        return ApiResponse.ok(SessionContext.requireUser(session));
    }
}
