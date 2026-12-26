package com.smartedu.edusmart.common.controller;

import com.smartedu.edusmart.common.dto.ApiResponse;
import com.smartedu.edusmart.common.dto.ProfileUpdateRequest;
import com.smartedu.edusmart.common.dto.UserVO;
import com.smartedu.edusmart.common.service.ProfileService;
import com.smartedu.edusmart.common.util.SessionContext;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    @PutMapping
    public ApiResponse<UserVO> update(@RequestBody ProfileUpdateRequest req, HttpSession session) {
        UserVO current = SessionContext.requireUser(session);
        UserVO updated = profileService.update(current.userId(), req);
        session.setAttribute(SessionContext.LOGIN_USER, updated);
        return ApiResponse.ok("个人信息已更新", updated);
    }
}
