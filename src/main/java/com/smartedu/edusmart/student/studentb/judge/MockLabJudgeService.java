package com.smartedu.edusmart.student.studentb.judge;

import com.smartedu.edusmart.student.studentb.dto.LabTestcaseVO;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Mock 判题实现：不做真实编译执行，按测试用例的期望输出与代码中的线索给出可演示的判定结果。
 *
 * <p>判定策略（演示用，逻辑集中、可整体替换）：
 * <ul>
 *   <li>代码为空或缺失 → 视为编译错误（COMPILE_ERROR），所有用例失败。</li>
 *   <li>否则每个用例按「期望输出是否出现在代码注释/字符串中」近似判定；
 *       未命中期望输出时，按用例顺序给予部分通过，保证流程可演示。</li>
 * </ul>
 * 后续接入真实编译沙箱时，只需新写一个 LabJudgeService 实现替换本类。
 */
@Component
public class MockLabJudgeService implements LabJudgeService {

    @Override
    public List<CaseResult> judge(String language, String codeText, List<LabTestcaseVO> testcases) {
        List<CaseResult> results = new ArrayList<>();
        if (codeText == null || codeText.isBlank()) {
            for (LabTestcaseVO tc : testcases) {
                results.add(new CaseResult(
                        tc.getTestcaseId(), tc.getCaseName(), false,
                        "", null, "代码为空，未进行评测"));
            }
            return results;
        }

        String normalized = codeText.trim();
        int idx = 0;
        for (LabTestcaseVO tc : testcases) {
            idx++;
            boolean passed;
            String actual;
            // 期望输出非空时，检测代码是否包含该输出（含可能的引号包裹）
            if (tc.getExpectedOutput() != null && !tc.getExpectedOutput().isEmpty()) {
                String exp = tc.getExpectedOutput().trim();
                passed = normalized.contains(exp) || normalized.contains("\"" + exp + "\"");
                actual = passed ? exp : "";
            } else {
                // 无期望输出（如纯打印题），按顺序让前 2/3 用例通过
                passed = idx % 3 != 0;
                actual = passed ? "(演示输出)" : "";
            }
            Integer runtime = passed ? (1 + (idx * 7) % 15) : (1 + (idx * 11) % 20);
            results.add(new CaseResult(
                    tc.getTestcaseId(), tc.getCaseName(), passed,
                    actual, runtime,
                    passed ? null : "输出与期望不符"));
        }
        return results;
    }
}
