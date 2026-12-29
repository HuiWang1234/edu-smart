package com.smartedu.edusmart.student.studentb.controller;

import com.smartedu.edusmart.common.dto.ApiResponse;
import com.smartedu.edusmart.common.dto.UserVO;
import com.smartedu.edusmart.common.entity.SysUserNotificationSetting;
import com.smartedu.edusmart.common.util.SessionContext;
import com.smartedu.edusmart.student.studentb.dto.CenterClassVO;
import com.smartedu.edusmart.student.studentb.dto.CenterGradesVO;
import com.smartedu.edusmart.student.studentb.dto.NotificationSettingRequest;
import com.smartedu.edusmart.student.studentb.service.StudentCenterService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 学生端「个人中心」：我的课程与班级、我的成绩与实验记录、通知设置。
 */
@RestController
@RequestMapping("/api/student/center")
@RequiredArgsConstructor
public class StudentCenterController {

    private final StudentCenterService centerService;

    @GetMapping("/classes")
    public ApiResponse<List<CenterClassVO>> classes(HttpSession session) {
        UserVO user = SessionContext.requireStudent(session);
        return ApiResponse.ok(centerService.myClasses(user));
    }

    @GetMapping("/grades")
    public ApiResponse<CenterGradesVO> grades(HttpSession session) {
        UserVO user = SessionContext.requireStudent(session);
        return ApiResponse.ok(centerService.myGrades(user));
    }

    @GetMapping("/notification-setting")
    public ApiResponse<SysUserNotificationSetting> notificationSetting(HttpSession session) {
        UserVO user = SessionContext.requireStudent(session);
        return ApiResponse.ok(centerService.myNotificationSetting(user));
    }

    @PutMapping("/notification-setting")
    public ApiResponse<SysUserNotificationSetting> saveNotificationSetting(
            @Valid @RequestBody NotificationSettingRequest req, HttpSession session) {
        UserVO user = SessionContext.requireStudent(session);
        return ApiResponse.ok("通知设置已保存", centerService.saveNotificationSetting(user, req));
    }
}
