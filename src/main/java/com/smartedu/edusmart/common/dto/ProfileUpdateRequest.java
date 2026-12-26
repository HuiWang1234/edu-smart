package com.smartedu.edusmart.common.dto;

/**
 * 三端通用的个人信息修改请求；登录账号、角色、学号、审核状态不可自助修改
 */
public record ProfileUpdateRequest(
        String realName,
        String gender,
        String phone,
        String email,
        String grade,
        String major
) {
}
