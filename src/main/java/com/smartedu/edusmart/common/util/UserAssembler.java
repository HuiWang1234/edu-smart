package com.smartedu.edusmart.common.util;

import com.smartedu.edusmart.common.dto.UserVO;
import com.smartedu.edusmart.common.entity.SysUser;

public final class UserAssembler {

    private UserAssembler() {
    }

    public static UserVO toVO(SysUser u) {
        return new UserVO(
                u.getUserId(), u.getUsername(), u.getRealName(),
                u.getRoleCode(), u.getRoleName(), u.getStudentNo(), u.getGender(),
                u.getPhone(), u.getEmail(), u.getAvatarUrl(), u.getGrade(), u.getMajor(),
                u.getStatus(), u.getAuditStatus(), u.getAuditRemark(), u.getCreatedAt(),
                UserVO.homePathOf(u.getRoleCode())
        );
    }
}
