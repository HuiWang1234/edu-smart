package com.smartedu.edusmart.admin.service;

import com.smartedu.edusmart.admin.dto.AccountStatusRequest;
import com.smartedu.edusmart.admin.dto.LoginLogVO;
import com.smartedu.edusmart.admin.dto.PasswordResetRequest;
import com.smartedu.edusmart.admin.mapper.AdminAccountMapper;
import com.smartedu.edusmart.common.dto.PageResult;
import com.smartedu.edusmart.common.dto.UserVO;
import com.smartedu.edusmart.common.entity.SysUser;
import com.smartedu.edusmart.common.exception.BizException;
import com.smartedu.edusmart.common.mapper.SysUserMapper;
import com.smartedu.edusmart.common.util.UserAssembler;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 账号运维：账号启用停用、密码重置、登录记录查询 */
@Service
@RequiredArgsConstructor
public class AdminAccountService {

    private final AdminAccountMapper accountMapper;
    private final SysUserMapper userMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public PageResult<UserVO> listUsers(String keyword, String roleCode, String status, int page, int size) {
        int p = Math.max(page, 1);
        int s = Math.min(Math.max(size, 1), 100);
        String kw = trimToNull(keyword);
        String rc = trimToNull(roleCode);
        String st = trimToNull(status);
        long total = accountMapper.countUsers(kw, rc, st);
        List<UserVO> items = accountMapper.listUsers(kw, rc, st, (p - 1) * s, s).stream()
                .map(UserAssembler::toVO)
                .toList();
        return PageResult.of(items, total, p, s);
    }

    public UserVO updateStatus(UserVO current, AccountStatusRequest req) {
        if (req == null || req.userId() == null) {
            throw new BizException(400, "缺少用户 ID");
        }
        String status = req.status() == null ? "" : req.status().trim().toUpperCase();
        if (!"ACTIVE".equals(status) && !"DISABLED".equals(status)) {
            throw new BizException(400, "账号状态须为 ACTIVE 或 DISABLED");
        }
        if ("DISABLED".equals(status) && current != null && current.userId().equals(req.userId())) {
            throw new BizException(400, "不能停用当前登录的管理员账号");
        }
        SysUser user = userMapper.findById(req.userId());
        if (user == null) {
            throw new BizException(404, "用户不存在");
        }
        accountMapper.updateStatus(req.userId(), status);
        return UserAssembler.toVO(userMapper.findById(req.userId()));
    }

    public UserVO resetPassword(PasswordResetRequest req) {
        if (req == null || req.userId() == null) {
            throw new BizException(400, "缺少用户 ID");
        }
        String password = req.newPassword() == null ? "" : req.newPassword();
        if (password.length() < 6 || password.length() > 64) {
            throw new BizException(400, "新密码长度须为 6~64 个字符");
        }
        SysUser user = userMapper.findById(req.userId());
        if (user == null) {
            throw new BizException(404, "用户不存在");
        }
        accountMapper.updatePasswordHash(req.userId(), passwordEncoder.encode(password));
        return UserAssembler.toVO(userMapper.findById(req.userId()));
    }

    public PageResult<LoginLogVO> listLoginLogs(String keyword, String result, int page, int size) {
        int p = Math.max(page, 1);
        int s = Math.min(Math.max(size, 1), 100);
        String kw = trimToNull(keyword);
        String rs = trimToNull(result);
        long total = accountMapper.countLoginLogs(kw, rs);
        List<LoginLogVO> items = accountMapper.listLoginLogs(kw, rs, (p - 1) * s, s);
        return PageResult.of(items, total, p, s);
    }

    public Map<String, Object> stats() {
        Map<String, Object> row = accountMapper.accountStats();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalUsers", num(row, "total_users"));
        result.put("activeUsers", num(row, "active_users"));
        result.put("disabledUsers", num(row, "disabled_users"));
        result.put("totalLogs", num(row, "total_logs"));
        result.put("todaySuccess", num(row, "today_success"));
        result.put("todayFail", num(row, "today_fail"));
        return result;
    }

    private static long num(Map<String, Object> row, String key) {
        Object v = row == null ? null : row.get(key);
        return v instanceof Number n ? n.longValue() : 0L;
    }

    private static String trimToNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
