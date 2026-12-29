package com.smartedu.edusmart.student.studentb.judge;

import com.smartedu.edusmart.student.studentb.dto.LabJudgeResultVO;
import com.smartedu.edusmart.student.studentb.dto.LabTestcaseVO;

import java.util.List;

/**
 * 在线评测判题接口：对一份提交代码，针对测试用例执行评测，返回每个用例的结果。
 * 当前由 Mock 实现提供；未来接入真实编译沙箱时，替换实现即可，无需改动业务层。
 */
public interface LabJudgeService {

    /** 单个测试用例的判题结果（内部记录，含运行时数据） */
    record CaseResult(
            Long testcaseId,
            String caseName,
            boolean passed,
            String actualOutput,
            Integer runtimeMs,
            String errorMessage
    ) {
    }

    /**
     * 执行评测。
     *
     * @param language  编程语言（C / CPP / JAVA / PYTHON）
     * @param codeText  提交的代码
     * @param testcases 测试用例列表
     * @return 每个用例的判题结果，顺序与 testcases 一致
     */
    List<CaseResult> judge(String language, String codeText, List<LabTestcaseVO> testcases);
}
