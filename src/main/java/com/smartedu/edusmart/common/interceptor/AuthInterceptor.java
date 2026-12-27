package com.smartedu.edusmart.common.interceptor;

import com.smartedu.edusmart.common.annotation.RequireRole;
import com.smartedu.edusmart.common.constant.PermissionCatalog;
import com.smartedu.edusmart.common.dto.UserVO;
import com.smartedu.edusmart.common.service.SessionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

/**
 * 统一登录鉴权与权限校验：
 * 1. /api/** 校验登录态与角色，未登录返回 401 JSON，越权返回 403 JSON；
 * 2. 三端页面与公共个人页在服务端校验角色，未登录重定向登录页，越权重定向本人主页；
 * 3. 每次请求以数据库最新用户状态刷新会话，账号停用/角色变更后即时生效。
 */
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final SessionService sessionService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        String path = request.getRequestURI();
        if (isApi(path)) {
            return checkApi(request, response, handler, path);
        }
        return checkPage(request, response, path);
    }

    private boolean checkApi(HttpServletRequest request, HttpServletResponse response,
                             Object handler, String path) throws IOException {
        // 登录与注册接口本身不需要登录态
        if (path.equals("/api/auth/login") || path.equals("/api/auth/register")) {
            return true;
        }
        UserVO user = resolve(request);
        if (user == null) {
            writeJson(response, 401, "未登录或登录已过期，请重新登录");
            return false;
        }
        List<String> allowed = requiredRoles(handler, path);
        if (allowed != null && !allowed.isEmpty() && !allowed.contains(user.roleCode())) {
            writeJson(response, 403, "无权访问该功能（仅 " + String.join("/", allowed) + " 可访问）");
            return false;
        }
        return true;
    }

    private boolean checkPage(HttpServletRequest request, HttpServletResponse response,
                              String path) throws IOException {
        if (isPublicResource(path)) {
            return true;
        }
        // 根路径与 /home 由 PageController 按登录角色跳转；此处仅清理失效会话
        if (path.equals("/") || path.equals("/home") || path.startsWith("/home/")) {
            resolve(request);
            return true;
        }
        UserVO user = resolve(request);
        if (user == null) {
            String query = request.getQueryString();
            String target = path + (query == null ? "" : "?" + query);
            response.sendRedirect("/login.html?redirect=" + URLEncoder.encode(target, StandardCharsets.UTF_8));
            return false;
        }
        if (!PermissionCatalog.canAccessPage(user.roleCode(), path)) {
            response.sendRedirect(UserVO.homePathOf(user.roleCode()));
            return false;
        }
        return true;
    }

    private UserVO resolve(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session == null ? null : sessionService.resolve(session);
    }

    /** 方法/类上的 @RequireRole 优先；未标注则按 /api/{role}/** 前缀推断 */
    private List<String> requiredRoles(Object handler, String path) {
        if (handler instanceof HandlerMethod hm) {
            RequireRole annotation = hm.getMethodAnnotation(RequireRole.class);
            if (annotation == null) {
                annotation = hm.getBeanType().getAnnotation(RequireRole.class);
            }
            if (annotation != null) {
                return Arrays.asList(annotation.value());
            }
        }
        String role = PermissionCatalog.roleOfApiPath(path);
        return role == null ? null : List.of(role);
    }

    private void writeJson(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        String safe = message == null ? "" : message
                .replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r");
        response.getWriter().write("{\"code\":" + status + ",\"message\":\"" + safe + "\",\"data\":null}");
    }

    private static boolean isApi(String path) {
        return path.startsWith("/api/");
    }

    private static boolean isPublicResource(String path) {
        return path.equals("/login.html") || path.equals("/register.html")
                || path.startsWith("/favicon.") || path.equals("/error")
                || (path.startsWith("/common/") && !path.endsWith(".html"));
    }
}
