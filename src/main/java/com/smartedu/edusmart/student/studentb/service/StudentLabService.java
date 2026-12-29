package com.smartedu.edusmart.student.studentb.service;

import com.smartedu.edusmart.common.constant.Dict;
import com.smartedu.edusmart.common.dto.UserVO;
import com.smartedu.edusmart.common.entity.LabJudgeResult;
import com.smartedu.edusmart.common.entity.LabSubmission;
import com.smartedu.edusmart.common.exception.BizException;
import com.smartedu.edusmart.student.studentb.dto.*;
import com.smartedu.edusmart.student.studentb.judge.LabJudgeService;
import com.smartedu.edusmart.student.studentb.mapper.StudentLabMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * 学生端「在线实验与评测」业务：实验列表、详情、提交评测、结果查询、历史提交。
 * 判题逻辑通过 {@link LabJudgeService} 抽象，当前为 Mock 实现。
 */
@Service
@RequiredArgsConstructor
public class StudentLabService {

    private final StudentLabMapper labMapper;
    private final LabJudgeService judgeService;

    /** 我的实验列表 */
    public List<LabListVO> myExperiments(UserVO user) {
        return labMapper.listMyExperiments(user.userId());
    }

    /** 实验详情（隐藏测试用例脱敏） */
    public LabDetailVO experimentDetail(Long experimentId) {
        LabDetailVO detail = labMapper.findExperimentDetail(experimentId);
        if (detail == null) {
            throw new BizException(404, "实验不存在");
        }
        List<LabTestcaseVO> testcases = labMapper.listTestcases(experimentId);
        detail.setTestcaseCount(testcases.size());
        // 隐藏用例不展示输入/期望输出
        for (LabTestcaseVO tc : testcases) {
            if (Boolean.TRUE.equals(tc.getIsHidden())) {
                tc.setInputData(null);
                tc.setExpectedOutput(null);
            }
        }
        detail.setTestcases(testcases);
        return detail;
    }

    /** 提交代码并执行评测 */
    @Transactional
    public LabSubmissionVO submit(UserVO user, LabSubmitRequest req) {
        LabDetailVO exp = labMapper.findExperimentDetail(req.getExperimentId());
        if (exp == null) {
            throw new BizException(404, "实验不存在");
        }
        String language = req.getLanguage() != null && !req.getLanguage().isBlank()
                ? req.getLanguage().toUpperCase()
                : (exp.getLanguage() != null && !exp.getLanguage().isBlank()
                        ? exp.getLanguage().toUpperCase()
                        : Dict.Language.C);

        long start = System.currentTimeMillis();

        // 1. 创建提交记录（初始 JUDGING）
        LabSubmission submission = new LabSubmission();
        submission.setExperimentId(req.getExperimentId());
        submission.setStudentId(user.userId());
        submission.setCodeText(req.getCodeText());
        submission.setLanguage(language);
        submission.setStatus(Dict.LabSubmissionStatus.JUDGING);
        labMapper.insertSubmission(submission);

        // 2. 取测试用例并执行判题
        List<LabTestcaseVO> testcases = labMapper.listTestcases(req.getExperimentId());
        List<LabJudgeService.CaseResult> caseResults = judgeService.judge(language, req.getCodeText(), testcases);

        // 3. 汇总结果
        int passed = 0;
        BigDecimal totalScore = BigDecimal.ZERO;
        String compileOutput = "评测完成";
        String errorMessage = null;
        boolean compileError = caseResults.stream()
                .anyMatch(r -> r.errorMessage() != null && r.errorMessage().contains("代码为空"));

        for (int i = 0; i < caseResults.size(); i++) {
            LabJudgeService.CaseResult cr = caseResults.get(i);
            LabTestcaseVO tc = testcases.get(i);
            LabJudgeResult jr = new LabJudgeResult();
            jr.setSubmissionId(submission.getSubmissionId());
            jr.setTestcaseId(cr.testcaseId());
            jr.setCaseName(cr.caseName());
            jr.setPassed(cr.passed());
            jr.setActualOutput(cr.actualOutput());
            jr.setRuntimeMs(cr.runtimeMs());
            jr.setErrorMessage(cr.errorMessage());
            if (cr.passed()) {
                passed++;
                BigDecimal caseScore = tc.getScore() != null ? tc.getScore() : BigDecimal.ZERO;
                jr.setScore(caseScore);
                totalScore = totalScore.add(caseScore);
            } else {
                jr.setScore(BigDecimal.ZERO);
            }
            labMapper.insertJudgeResult(jr);
        }

        // 4. 确定最终状态
        String status;
        if (compileError) {
            status = Dict.LabSubmissionStatus.COMPILE_ERROR;
            compileOutput = "编译错误";
            errorMessage = "代码为空，无法编译";
        } else if (testcases.isEmpty()) {
            status = Dict.LabSubmissionStatus.ACCEPTED;
        } else if (passed == testcases.size()) {
            status = Dict.LabSubmissionStatus.ACCEPTED;
        } else {
            status = Dict.LabSubmissionStatus.WRONG_ANSWER;
        }

        int judgeDurationMs = (int) (System.currentTimeMillis() - start);
        submission.setStatus(status);
        submission.setCompileOutput(compileOutput);
        submission.setScore(totalScore);
        submission.setPassedCount(passed);
        submission.setTotalCount(testcases.size());
        submission.setJudgeDurationMs(judgeDurationMs);
        submission.setErrorMessage(errorMessage);
        labMapper.updateSubmissionResult(submission);

        return findSubmission(submission.getSubmissionId());
    }

    /** 查询一次提交的评测结果 */
    public LabSubmissionVO findSubmission(Long submissionId) {
        LabSubmissionVO vo = labMapper.findSubmission(submissionId);
        if (vo == null) {
            throw new BizException(404, "提交记录不存在");
        }
        vo.setResults(labMapper.listJudgeResults(submissionId));
        return vo;
    }

    /** 某实验的历史提交 */
    public List<LabHistoryVO> history(Long experimentId, UserVO user) {
        return labMapper.listHistory(experimentId, user.userId());
    }
}
