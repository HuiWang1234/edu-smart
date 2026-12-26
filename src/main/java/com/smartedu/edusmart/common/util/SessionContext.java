package com.smartedu.edusmart.common.util;

import com.smartedu.edusmart.common.dto.UserVO;
import com.smartedu.edusmart.common.exception.BizException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public final class SessionContext {

    public static final String LOGIN_USER = "LOGIN_USER";

    private SessionContext() {
    }

    public static UserVO currentUser(HttpSession session) {
        return (UserVO) session.getAttribute(LOGIN_USER);
    }

    public static UserVO requireUser(HttpSession session) {
        UserVO user = currentUser(session);
        if (user == null) {
            throw new BizException(401, "未登录或登录已过期，请重新登录");
        }
        return user;
    }

    public static UserVO requireAdmin(HttpSession session) {
        return requireRole(session, "ADMIN");
    }

    public static UserVO requireTeacher(HttpSession session) {
        return requireRole(session, "TEACHER");
    }

    public static UserVO requireStudent(HttpSession session) {
        return requireRole(session, "STUDENT");
    }

    public static UserVO requireRole(HttpSession session, String roleCode) {
        UserVO user = requireUser(session);
        if (!roleCode.equals(user.roleCode())) {
            throw new BizException(403, "仅该角色可访问该功能");
        }
        return user;
    }

    public static String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
