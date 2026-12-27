package com.smartedu.edusmart.common.service;

import com.smartedu.edusmart.common.constant.Dict;
import com.smartedu.edusmart.common.dto.UserVO;
import com.smartedu.edusmart.common.entity.SysUser;
import com.smartedu.edusmart.common.mapper.SysUserMapper;
import com.smartedu.edusmart.common.util.SessionContext;
import com.smartedu.edusmart.common.util.UserAssembler;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 会话与登录态实时校验：以数据库最新状态为准，防止账号被停用/驳回/改角色后旧会话继续有效
 */
@Service
@RequiredArgsConstructor
public class SessionService {

    private final SysUserMapper userMapper;

    /**
     * 校验并刷新会话用户；返回 null 表示未登录或登录态已失效（已清理会话）
     */
    public UserVO resolve(HttpSession session) {
        UserVO cached = SessionContext.currentUser(session);
        if (cached == null) {
            return null;
        }
        SysUser latest = userMapper.findById(cached.userId());
        if (latest == null
                || !Dict.UserStatus.ACTIVE.equals(latest.getStatus())
                || !Dict.AuditStatus.APPROVED.equals(latest.getAuditStatus())) {
            session.invalidate();
            return null;
        }
        UserVO fresh = UserAssembler.toVO(latest);
        if (!fresh.equals(cached)) {
            session.setAttribute(SessionContext.LOGIN_USER, fresh);
        }
        return fresh;
    }
}
