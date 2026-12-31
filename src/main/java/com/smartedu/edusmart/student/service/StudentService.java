package com.smartedu.edusmart.student.service;

import com.smartedu.edusmart.common.dto.UserVO;
import com.smartedu.edusmart.common.exception.BizException;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 学生端业务服务（后续课程、作业、考试、AI 助教、实验等业务在此包下扩展）
 */
@Service
public class StudentService {

    public Map<String, Object> homeSummary(UserVO user) {
        if (!"STUDENT".equals(user.roleCode())) {
            throw new BizException(403, "仅学生可访问学生端数据");
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("user", user);
        data.put("modules", List.of(
                "课程学习", "作业提交", "在线考试", "课程 AI 助教", "在线实验与评测", "知识图谱", "个人中心"
        ));
        return data;
    }
}
