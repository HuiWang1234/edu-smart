package com.smartedu.edusmart.common.controller;

import com.smartedu.edusmart.common.constant.PermissionCatalog;
import com.smartedu.edusmart.common.dto.ApiResponse;
import com.smartedu.edusmart.common.dto.LoginRequest;
import com.smartedu.edusmart.common.dto.RegisterRequest;
import com.smartedu.edusmart.common.dto.RolePermissionVO;
import com.smartedu.edusmart.common.dto.UserVO;
import com.smartedu.edusmart.common.exception.BizException;
import com.smartedu.edusmart.common.service.AuthService;
import com.smartedu.edusmart.common.service.SessionService;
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
    private final SessionService sessionService;

    @PostMapping("/login")
    public ApiResponse<UserVO> login(@RequestBody LoginRequest req, HttpServletRequest request,
                                     HttpSession session) {
        UserVO user = authService.login(req, SessionContext.clientIp(request));
        session.setAttribute(SessionContext.LOGIN_USER, user);
        // 登录成功后更换会话 ID，防止会话固定攻击
        request.changeSessionId();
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
        UserVO user = sessionService.resolve(session);
        if (user == null) {
            throw new BizException(401, "未登录或登录已过期，请重新登录");
        }
        return ApiResponse.ok(user);
    }

    /** 当前角色的权限视图（路径前缀与菜单集合） */
    @GetMapping("/permissions")
    public ApiResponse<RolePermissionVO> permissions(HttpSession session) {
        UserVO user = sessionService.resolve(session);
        if (user == null) {
            throw new BizException(401, "未登录或登录已过期，请重新登录");
        }
        return ApiResponse.ok(new RolePermissionVO(
                user.roleCode(), user.roleName(), user.homePath(),
                PermissionCatalog.pagePrefix(user.roleCode()),
                PermissionCatalog.apiPrefixes(user.roleCode()),
                PermissionCatalog.menuKeys(user.roleCode())
        ));
    }
}
