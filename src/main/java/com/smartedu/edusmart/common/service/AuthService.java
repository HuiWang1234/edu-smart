package com.smartedu.edusmart.common.service;

import com.smartedu.edusmart.common.dto.LoginRequest;
import com.smartedu.edusmart.common.dto.RegisterRequest;
import com.smartedu.edusmart.common.dto.UserVO;
import com.smartedu.edusmart.common.entity.SysRole;
import com.smartedu.edusmart.common.entity.SysLoginLog;
import com.smartedu.edusmart.common.entity.SysUser;
import com.smartedu.edusmart.common.exception.BizException;
import com.smartedu.edusmart.common.mapper.SysLoginLogMapper;
import com.smartedu.edusmart.common.mapper.SysRoleMapper;
import com.smartedu.edusmart.common.mapper.SysUserMapper;
import com.smartedu.edusmart.common.util.UserAssembler;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysLoginLogMapper loginLogMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserVO login(LoginRequest req, String loginIp) {
        String username = req.username() == null ? "" : req.username().trim();
        String password = req.password() == null ? "" : req.password();
        SysUser user = userMapper.findByUsername(username);

        if (user == null) {
            recordLogin(username, null, loginIp, "FAIL", "账号不存在");
            throw new BizException(401, "账号不存在");
        }
        if (password.isBlank() || !passwordEncoder.matches(password, user.getPasswordHash())) {
            recordLogin(username, user.getUserId(), loginIp, "FAIL", "密码错误");
            throw new BizException(401, "密码错误");
        }
        if ("DISABLED".equals(user.getStatus())) {
            recordLogin(username, user.getUserId(), loginIp, "FAIL", "账号已停用");
            throw new BizException(401, "账号已停用，请联系管理员");
        }
        if ("PENDING".equals(user.getAuditStatus())) {
            recordLogin(username, user.getUserId(), loginIp, "FAIL", "账号待审核");
            throw new BizException(401, "账号待审核，请等待管理员审核");
        }
        if ("REJECTED".equals(user.getAuditStatus())) {
            recordLogin(username, user.getUserId(), loginIp, "FAIL", "账号审核未通过");
            String remark = user.getAuditRemark();
            throw new BizException(401,
                    remark == null || remark.isBlank() ? "账号审核未通过" : "账号审核未通过：" + remark);
        }

        recordLogin(username, user.getUserId(), loginIp, "SUCCESS", null);
        return UserAssembler.toVO(user);
    }

    public UserVO register(RegisterRequest req) {
        String username = clean(req.username());
        String realName = clean(req.realName());
        String roleCode = clean(req.roleCode());
        String studentNo = clean(req.studentNo());
        String gender = clean(req.gender());
        String phone = clean(req.phone());
        String email = clean(req.email());
        String grade = clean(req.grade());
        String major = clean(req.major());
        String password = req.password() == null ? "" : req.password();

        if (!"TEACHER".equals(roleCode) && !"STUDENT".equals(roleCode)) {
            throw new BizException(400, "仅支持教师或学生注册，管理员账号由系统分配");
        }
        if (username.length() < 3 || username.length() > 64) {
            throw new BizException(400, "登录账号长度须为 3~64 个字符");
        }
        if (password.length() < 6) {
            throw new BizException(400, "密码长度不能少于 6 位");
        }
        if (realName.isBlank()) {
            throw new BizException(400, "请填写姓名");
        }
        if (phone.isBlank()) {
            throw new BizException(400, "请填写手机号");
        }
        if ("STUDENT".equals(roleCode) && studentNo.isBlank()) {
            throw new BizException(400, "学生注册必须填写学号");
        }
        if (gender != null && !gender.isBlank() && !gender.matches("M|F|OTHER")) {
            throw new BizException(400, "性别取值不合法");
        }

        if (userMapper.countByUsername(username) > 0) {
            throw new BizException(400, "登录账号已存在");
        }
        if (!studentNo.isBlank() && userMapper.countByStudentNo(studentNo) > 0) {
            throw new BizException(400, "学号已存在");
        }
        if (userMapper.countByPhone(phone) > 0) {
            throw new BizException(400, "手机号已被注册");
        }
        if (!email.isBlank() && userMapper.countByEmail(email) > 0) {
            throw new BizException(400, "邮箱已被注册");
        }

        SysRole role = roleMapper.findByCode(roleCode);
        if (role == null) {
            throw new BizException(500, "角色数据未初始化，请先执行 sys_role 初始数据脚本");
        }

        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRealName(realName);
        user.setRoleId(role.getRoleId());
        user.setStudentNo(studentNo.isBlank() ? null : studentNo);
        user.setGender(gender.isBlank() ? null : gender);
        user.setPhone(phone);
        user.setEmail(email.isBlank() ? null : email);
        user.setGrade(grade.isBlank() ? null : grade);
        user.setMajor(major.isBlank() ? null : major);
        user.setStatus("ACTIVE");
        user.setAuditStatus("PENDING");
        userMapper.insert(user);

        user.setRoleCode(role.getRoleCode());
        user.setRoleName(role.getRoleName());
        return UserAssembler.toVO(user);
    }

    private void recordLogin(String usernameAttempt, Long userId,
                             String loginIp, String result, String failReason) {
        SysLoginLog log = new SysLoginLog();
        log.setUserId(userId);
        log.setUsernameAttempt(usernameAttempt);
        log.setLoginIp(loginIp);
        log.setLoginResult(result);
        log.setFailReason(failReason);
        loginLogMapper.insert(log);
    }

    private String clean(String s) {
        return s == null ? "" : s.trim();
    }
}
