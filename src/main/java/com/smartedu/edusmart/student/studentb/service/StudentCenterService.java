package com.smartedu.edusmart.student.studentb.service;

import com.smartedu.edusmart.common.dto.UserVO;
import com.smartedu.edusmart.common.entity.SysUserNotificationSetting;
import com.smartedu.edusmart.common.exception.BizException;
import com.smartedu.edusmart.common.mapper.SysUserNotificationSettingMapper;
import com.smartedu.edusmart.student.studentb.dto.*;
import com.smartedu.edusmart.student.studentb.mapper.StudentCenterMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * 学生端「个人中心」业务：我的课程与班级、我的成绩与实验记录、通知设置。
 */
@Service
@RequiredArgsConstructor
public class StudentCenterService {

    private final StudentCenterMapper centerMapper;
    private final SysUserNotificationSettingMapper settingMapper;

    /** 我的班级及每个班级关联的课程 */
    public List<CenterClassVO> myClasses(UserVO user) {
        List<CenterClassVO> classes = centerMapper.listClasses(user.userId());
        for (CenterClassVO c : classes) {
            c.setCourses(centerMapper.listCourses(c.getClassId()));
        }
        return classes;
    }

    /** 我的成绩与实验记录（含汇总指标） */
    public CenterGradesVO myGrades(UserVO user) {
        Long userId = user.userId();
        List<CenterGradeVO> homework = centerMapper.listHomeworkGrades(userId);
        List<CenterGradeVO> exam = centerMapper.listExamGrades(userId);
        List<CenterGradeVO> lab = centerMapper.listLabGrades(userId);

        CenterGradesVO vo = new CenterGradesVO();
        vo.setCourseCount(centerMapper.countCourses(userId));

        vo.setHomeworkSubmitted(homework.size());
        vo.setHomeworkGraded(countGraded(homework));
        vo.setHomeworkAvg(avgOf(homework));

        vo.setExamSubmitted(exam.size());
        vo.setExamGraded(countGraded(exam));
        vo.setExamAvg(avgOf(exam));

        vo.setLabJudged(countJudged(lab));
        vo.setLabAccepted(countAccepted(lab));
        vo.setLabAvg(avgOf(lab));

        List<CenterGradeVO> items = new java.util.ArrayList<>();
        items.addAll(homework);
        items.addAll(exam);
        items.addAll(lab);
        items.sort((a, b) -> {
            java.time.OffsetDateTime ta = a.getSubmitTime();
            java.time.OffsetDateTime tb = b.getSubmitTime();
            if (ta == null && tb == null) return 0;
            if (ta == null) return 1;
            if (tb == null) return -1;
            return tb.compareTo(ta);
        });
        vo.setItems(items);
        return vo;
    }

    /** 读取通知设置；无记录时返回默认全开 */
    public SysUserNotificationSetting myNotificationSetting(UserVO user) {
        SysUserNotificationSetting s = settingMapper.findById(user.userId());
        if (s == null) {
            s = new SysUserNotificationSetting();
            s.setUserId(user.userId());
            s.setHomeworkRemind(true);
            s.setExamRemind(true);
            s.setLabRemind(true);
            s.setGradeRemind(true);
        }
        return s;
    }

    /** 保存通知设置（upsert） */
    @Transactional
    public SysUserNotificationSetting saveNotificationSetting(UserVO user, NotificationSettingRequest req) {
        SysUserNotificationSetting s = new SysUserNotificationSetting();
        s.setUserId(user.userId());
        s.setHomeworkRemind(req.getHomeworkRemind());
        s.setExamRemind(req.getExamRemind());
        s.setLabRemind(req.getLabRemind());
        s.setGradeRemind(req.getGradeRemind());
        settingMapper.upsert(s);
        return settingMapper.findById(user.userId());
    }

    private long countGraded(List<CenterGradeVO> list) {
        return list.stream().filter(g -> g.getScore() != null).count();
    }

    private long countJudged(List<CenterGradeVO> list) {
        return list.stream().filter(g -> g.getScore() != null).count();
    }

    private long countAccepted(List<CenterGradeVO> list) {
        return list.stream()
                .filter(g -> g.getTotalCount() != null && g.getTotalCount() > 0)
                .filter(g -> g.getPassedCount() != null && g.getPassedCount() >= g.getTotalCount())
                .count();
    }

    private BigDecimal avgOf(List<CenterGradeVO> list) {
        List<BigDecimal> scores = list.stream()
                .map(CenterGradeVO::getScore)
                .filter(java.util.Objects::nonNull)
                .toList();
        if (scores.isEmpty()) return null;
        BigDecimal sum = scores.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(scores.size()), 2, RoundingMode.HALF_UP);
    }
}
