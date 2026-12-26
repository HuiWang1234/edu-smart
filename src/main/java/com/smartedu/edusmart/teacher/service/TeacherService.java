package com.smartedu.edusmart.teacher.service;

import com.smartedu.edusmart.common.dto.UserVO;
import com.smartedu.edusmart.common.exception.BizException;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 教师端业务服务（后续课程、作业、题库、考试、实验等业务在此包下扩展）
 */
@Service
public class TeacherService {

    public Map<String, Object> homeSummary(UserVO user) {
        if (!"TEACHER".equals(user.roleCode())) {
            throw new BizException(403, "仅教师可访问教师端数据");
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("user", user);
        data.put("modules", List.of(
                "课程管理", "作业管理", "题型题库", "考试管理", "实验管理", "知识图谱编辑", "站内通知"
        ));
        return data;
    }
}
