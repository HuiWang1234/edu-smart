package com.smartedu.edusmart.common.service;

import com.smartedu.edusmart.common.dto.ProfileUpdateRequest;
import com.smartedu.edusmart.common.dto.UserVO;
import com.smartedu.edusmart.common.entity.SysUser;
import com.smartedu.edusmart.common.exception.BizException;
import com.smartedu.edusmart.common.mapper.SysUserMapper;
import com.smartedu.edusmart.common.util.UserAssembler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 三端通用的个人信息维护：修改手机号、邮箱、姓名、性别、年级、专业等
 */
@Service
@RequiredArgsConstructor
public class ProfileService {

    private final SysUserMapper userMapper;

    public UserVO update(Long userId, ProfileUpdateRequest req) {
        SysUser current = userMapper.findById(userId);
        if (current == null) {
            throw new BizException(404, "用户不存在");
        }

        String realName = clean(req.realName());
        String gender = clean(req.gender());
        String phone = clean(req.phone());
        String email = clean(req.email());
        String grade = clean(req.grade());
        String major = clean(req.major());

        if (realName.isBlank() || realName.length() > 64) {
            throw new BizException(400, "姓名不能为空且不超过 64 个字符");
        }
        if (phone.isBlank() || phone.length() > 20) {
            throw new BizException(400, "手机号不能为空且不超过 20 个字符");
        }
        if (gender != null && !gender.isBlank() && !gender.matches("M|F|OTHER")) {
            throw new BizException(400, "性别取值不合法");
        }
        if (!email.isBlank() && (!email.contains("@") || email.length() > 128)) {
            throw new BizException(400, "邮箱格式不正确或超过 128 个字符");
        }
        if (grade.length() > 32 || major.length() > 64) {
            throw new BizException(400, "年级或专业长度超出限制");
        }

        if (userMapper.countPhoneExcludingSelf(phone, userId) > 0) {
            throw new BizException(400, "手机号已被其他账号使用");
        }
        if (!email.isBlank() && userMapper.countEmailExcludingSelf(email, userId) > 0) {
            throw new BizException(400, "邮箱已被其他账号使用");
        }

        userMapper.updateProfile(userId, realName, gender.isBlank() ? null : gender,
                phone, email.isBlank() ? null : email,
                grade.isBlank() ? null : grade, major.isBlank() ? null : major);
        return UserAssembler.toVO(userMapper.findById(userId));
    }

    private String clean(String s) {
        return s == null ? "" : s.trim();
    }
}
