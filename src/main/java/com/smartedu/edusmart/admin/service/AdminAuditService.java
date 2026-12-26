package com.smartedu.edusmart.admin.service;

import com.smartedu.edusmart.admin.dto.AuditDecision;
import com.smartedu.edusmart.common.dto.UserVO;
import com.smartedu.edusmart.common.entity.SysUser;
import com.smartedu.edusmart.common.exception.BizException;
import com.smartedu.edusmart.common.mapper.SysUserMapper;
import com.smartedu.edusmart.common.util.UserAssembler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminAuditService {

    private final SysUserMapper userMapper;

    public List<UserVO> listUsers(String auditStatus, String keyword) {
        return userMapper.listForAudit(auditStatus, keyword).stream()
                .map(UserAssembler::toVO)
                .toList();
    }

    public UserVO decide(AuditDecision decision) {
        if (decision.userId() == null) {
            throw new BizException(400, "缺少用户 ID");
        }
        String action = decision.decision() == null ? "" : decision.decision().trim().toUpperCase();
        if (!"APPROVE".equals(action) && !"REJECT".equals(action)) {
            throw new BizException(400, "审核操作须为 APPROVE 或 REJECT");
        }
        String remark = decision.remark() == null ? "" : decision.remark().trim();
        if ("REJECT".equals(action) && remark.isBlank()) {
            throw new BizException(400, "驳回时必须填写审核备注");
        }
        if (remark.length() > 255) {
            throw new BizException(400, "审核备注不能超过 255 个字符");
        }

        SysUser user = userMapper.findById(decision.userId());
        if (user == null) {
            throw new BizException(404, "用户不存在");
        }
        if ("APPROVE".equals(action)) {
            userMapper.updateAuditStatus(decision.userId(), "APPROVED", null);
        } else {
            userMapper.updateAuditStatus(decision.userId(), "REJECTED", remark);
        }
        return UserAssembler.toVO(userMapper.findById(decision.userId()));
    }

    public Map<String, Object> stats() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("PENDING", 0L);
        result.put("APPROVED", 0L);
        result.put("REJECTED", 0L);
        long total = 0;
        for (Map<String, Object> row : userMapper.countByAuditStatus()) {
            String status = String.valueOf(row.get("status"));
            long count = ((Number) row.get("count")).longValue();
            result.put(status, count);
            total += count;
        }
        result.put("TOTAL", total);
        return result;
    }
}
