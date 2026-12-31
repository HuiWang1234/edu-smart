package com.smartedu.edusmart.admin.service;

import com.smartedu.edusmart.admin.dto.ImportResultVO;
import com.smartedu.edusmart.admin.dto.StudentAccountVO;
import com.smartedu.edusmart.admin.dto.StudentAccountRequest;
import com.smartedu.edusmart.admin.mapper.AdminStudentMapper;
import com.smartedu.edusmart.common.constant.Dict;
import com.smartedu.edusmart.common.dto.PageResult;
import com.smartedu.edusmart.common.entity.SysUser;
import com.smartedu.edusmart.common.exception.BizException;
import com.smartedu.edusmart.common.mapper.SysUserMapper;
import com.smartedu.edusmart.common.service.SysConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 管理员端「学生账号维护」：全校学生档案、初始建号、编辑与调班、CSV 批量导入。
 * 启停与密码重置复用账号运维接口；导入不写 edu_student_import_log（教师端 C 课程班级名单专用）。
 */
@Service
@RequiredArgsConstructor
public class AdminStudentService {

    private static final String TEMPLATE_HEADER =
            "学号,姓名,登录账号,性别,手机号,邮箱,年级,专业,班级名称\r\n";

    private final AdminStudentMapper studentMapper;
    private final SysUserMapper baseUserMapper;
    private final SysConfigService sysConfigService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public PageResult<StudentAccountVO> list(String keyword, String classId, String grade,
                                             String status, int page, int size) {
        int p = Math.max(page, 1);
        int s = Math.min(Math.max(size, 1), 100);
        String kw = cleanToNull(keyword);
        String cid = cleanToNull(classId);
        String gr = cleanToNull(grade);
        String st = cleanToNull(status);
        long total = studentMapper.countStudents(kw, cid, gr, st);
        List<StudentAccountVO> items = studentMapper.listStudents(kw, cid, gr, st, (p - 1) * s, s);
        return PageResult.of(items, total, p, s);
    }

    public Map<String, Object> stats() {
        Map<String, Object> row = studentMapper.stats();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalStudents", num(row, "total_students"));
        result.put("assignedStudents", num(row, "assigned_students"));
        result.put("unassignedStudents", num(row, "unassigned_students"));
        result.put("disabledStudents", num(row, "disabled_students"));
        return result;
    }

    public StudentAccountVO detail(Long userId) {
        return requireStudent(userId);
    }

    public String templateCsv() {
        return "\uFEFF" + TEMPLATE_HEADER;
    }

    @Transactional
    public StudentAccountVO create(StudentAccountRequest req) {
        Fields f = validate(req, null);
        String rawPassword = clean(req == null ? null : req.password());
        if (rawPassword.isEmpty()) {
            rawPassword = sysConfigService.getOrDefault("default_user_password", "123456");
        }
        if (rawPassword.length() < 6 || rawPassword.length() > 64) {
            throw new BizException(400, "初始密码长度须为 6~64 个字符");
        }
        SysUser user = new SysUser();
        user.setUsername(f.username());
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setRealName(f.realName());
        user.setStudentNo(f.studentNo());
        user.setGender(f.gender());
        user.setPhone(f.phone());
        user.setEmail(f.email());
        user.setGrade(f.grade());
        user.setMajor(f.major());
        studentMapper.insertStudent(user);
        if (f.classId() != null) {
            studentMapper.insertClassLink(f.classId(), user.getUserId());
        }
        return requireStudent(user.getUserId());
    }

    @Transactional
    public StudentAccountVO update(Long userId, StudentAccountRequest req) {
        requireStudent(userId);
        Fields f = validate(req, userId);
        studentMapper.updateStudent(userId, f.username(), f.realName(), f.studentNo(),
                f.gender(), f.phone(), f.email(), f.grade(), f.major());
        // 调班：先清空原关联再写入新班级；classId 为 null 表示移出班级
        studentMapper.clearClassLink(userId);
        if (f.classId() != null) {
            studentMapper.insertClassLink(f.classId(), userId);
        }
        return requireStudent(userId);
    }

    /** CSV 批量导入：逐行校验与写入，返回成功/失败明细 */
    public ImportResultVO importCsv(String csvText) {
        if (csvText == null || csvText.isBlank()) {
            throw new BizException(400, "导入内容不能为空，请先选择 CSV 文件");
        }
        if (csvText.length() > 500_000) {
            throw new BizException(400, "单次导入文件过大，请控制在 500 行以内");
        }
        List<String[]> rows = parseCsv(csvText);
        if (rows.size() < 2) {
            throw new BizException(400, "CSV 至少需要表头和一行数据");
        }
        if (rows.size() > 501) {
            throw new BizException(400, "单次最多导入 500 条学生记录");
        }
        Map<String, Integer> col = headerIndex(rows.get(0));
        ImportResultVO result = new ImportResultVO();
        List<ImportResultVO.RowResult> details = new ArrayList<>();
        String defaultPassword = sysConfigService.getOrDefault("default_user_password", "123456");

        for (int i = 1; i < rows.size(); i++) {
            String[] cells = rows.get(i);
            if (isBlankRow(cells)) continue;
            result.setTotal(result.getTotal() + 1);
            ImportResultVO.RowResult rr = new ImportResultVO.RowResult();
            rr.setLine(i + 1);
            rr.setStudentNo(getCell(cells, col.get("studentNo")));
            rr.setUsername(getCell(cells, col.get("username")));
            try {
                String className = getCell(cells, col.get("className"));
                Long classId = null;
                if (!className.isEmpty()) {
                    classId = studentMapper.findClassIdByName(className);
                    if (classId == null) throw new BizException(400, "班级不存在：" + className);
                }
                StudentAccountRequest req = new StudentAccountRequest(
                        rr.getUsername(), getCell(cells, col.get("realName")), rr.getStudentNo(),
                        normalizeGender(getCell(cells, col.get("gender"))),
                        getCell(cells, col.get("phone")), getCell(cells, col.get("email")),
                        getCell(cells, col.get("grade")), getCell(cells, col.get("major")),
                        classId, defaultPassword);
                Fields f = validate(req, null);
                SysUser user = new SysUser();
                user.setUsername(f.username());
                user.setPasswordHash(passwordEncoder.encode(defaultPassword));
                user.setRealName(f.realName());
                user.setStudentNo(f.studentNo());
                user.setGender(f.gender());
                user.setPhone(f.phone());
                user.setEmail(f.email());
                user.setGrade(f.grade());
                user.setMajor(f.major());
                studentMapper.insertStudent(user);
                if (f.classId() != null) {
                    studentMapper.insertClassLink(f.classId(), user.getUserId());
                }
                rr.setOk(true);
                rr.setMessage("导入成功");
                result.setSuccess(result.getSuccess() + 1);
            } catch (BizException e) {
                rr.setOk(false);
                rr.setMessage(e.getMessage());
                result.setFail(result.getFail() + 1);
            } catch (Exception e) {
                rr.setOk(false);
                rr.setMessage("导入失败：" + e.getMessage());
                result.setFail(result.getFail() + 1);
            }
            details.add(rr);
        }
        result.setRows(details);
        return result;
    }

    private Fields validate(StudentAccountRequest req, Long excludeUserId) {
        if (req == null) throw new BizException(400, "请求参数不能为空");
        String username = clean(req.username());
        String realName = clean(req.realName());
        String studentNo = clean(req.studentNo());
        String gender = cleanToNull(req.gender());
        String phone = cleanToNull(req.phone());
        String email = cleanToNull(req.email());
        String grade = cleanToNull(req.grade());
        String major = cleanToNull(req.major());
        Long classId = req.classId();

        if (!username.matches("^[A-Za-z0-9_.-]{3,64}$")) {
            throw new BizException(400, "登录账号须为 3~64 位字母、数字、点、下划线或连字符");
        }
        if (excludeUserId == null ? baseUserMapper.countByUsername(username) > 0
                : studentMapper.countUsernameExcludingSelf(username, excludeUserId) > 0) {
            throw new BizException(400, "登录账号已存在：" + username);
        }
        if (realName.isEmpty() || realName.length() > 64) {
            throw new BizException(400, "姓名不能为空且不超过 64 个字符");
        }
        if (studentNo.isEmpty() || studentNo.length() > 32) {
            throw new BizException(400, "学号不能为空且不超过 32 个字符");
        }
        if (excludeUserId == null ? baseUserMapper.countByStudentNo(studentNo) > 0
                : studentMapper.countStudentNoExcludingSelf(studentNo, excludeUserId) > 0) {
            throw new BizException(400, "学号已存在：" + studentNo);
        }
        if (gender != null && !Set.of(Dict.Gender.M, Dict.Gender.F, Dict.Gender.OTHER).contains(gender)) {
            throw new BizException(400, "性别取值须为 M / F / OTHER");
        }
        if (phone != null) {
            if (!phone.matches("^[0-9+\\-\\s]{6,20}$")) {
                throw new BizException(400, "手机号格式不正确：" + phone);
            }
            if (baseUserMapper.countPhoneExcludingSelf(phone, excludeUserId == null ? -1L : excludeUserId) > 0) {
                throw new BizException(400, "手机号已被其他账号使用：" + phone);
            }
        }
        if (email != null) {
            if (email.length() > 128 || !email.contains("@")) {
                throw new BizException(400, "邮箱格式不正确：" + email);
            }
            if (baseUserMapper.countEmailExcludingSelf(email, excludeUserId == null ? -1L : excludeUserId) > 0) {
                throw new BizException(400, "邮箱已被其他账号使用：" + email);
            }
        }
        if (grade != null && grade.length() > 32) throw new BizException(400, "年级不超过 32 个字符");
        if (major != null && major.length() > 64) throw new BizException(400, "专业不超过 64 个字符");
        if (classId != null && studentMapper.countClassById(classId) == 0) {
            throw new BizException(400, "所选班级不存在");
        }
        return new Fields(username, realName, studentNo, gender, phone, email, grade, major, classId);
    }

    private record Fields(String username, String realName, String studentNo, String gender,
                          String phone, String email, String grade, String major, Long classId) {
    }

    private StudentAccountVO requireStudent(Long userId) {
        if (userId == null) throw new BizException(400, "缺少学生用户 ID");
        StudentAccountVO vo = studentMapper.findStudentById(userId);
        if (vo == null) throw new BizException(404, "学生账号不存在");
        return vo;
    }

    /** 解析带引号、逗号与换行的标准 CSV */
    private static List<String[]> parseCsv(String text) {
        String s = text.startsWith("\uFEFF") ? text.substring(1) : text;
        List<String[]> rows = new ArrayList<>();
        List<String> row = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < s.length() && s.charAt(i + 1) == '"') { field.append('"'); i++; }
                    else inQuotes = false;
                } else field.append(c);
            } else if (c == '"') {
                inQuotes = true;
            } else if (c == ',') {
                row.add(field.toString().trim()); field.setLength(0);
            } else if (c == '\r') {
                if (i + 1 < s.length() && s.charAt(i + 1) == '\n') i++;
                row.add(field.toString().trim()); field.setLength(0);
                rows.add(row.toArray(String[]::new)); row.clear();
            } else if (c == '\n') {
                row.add(field.toString().trim()); field.setLength(0);
                rows.add(row.toArray(String[]::new)); row.clear();
            } else field.append(c);
        }
        if (!field.isEmpty() || !row.isEmpty()) {
            row.add(field.toString().trim());
            rows.add(row.toArray(String[]::new));
        }
        return rows;
    }

    private static Map<String, Integer> headerIndex(String[] header) {
        Map<String, Integer> map = new HashMap<>();
        Map<String, String> alias = Map.ofEntries(
                Map.entry("学号", "studentNo"), Map.entry("student_no", "studentNo"), Map.entry("studentNo", "studentNo"),
                Map.entry("姓名", "realName"), Map.entry("real_name", "realName"), Map.entry("realName", "realName"),
                Map.entry("登录账号", "username"), Map.entry("账号", "username"), Map.entry("username", "username"),
                Map.entry("性别", "gender"), Map.entry("gender", "gender"),
                Map.entry("手机号", "phone"), Map.entry("电话", "phone"), Map.entry("phone", "phone"),
                Map.entry("邮箱", "email"), Map.entry("email", "email"),
                Map.entry("年级", "grade"), Map.entry("grade", "grade"),
                Map.entry("专业", "major"), Map.entry("major", "major"),
                Map.entry("班级名称", "className"), Map.entry("班级", "className"),
                Map.entry("class_name", "className"), Map.entry("className", "className"));
        for (int i = 0; i < header.length; i++) {
            String key = alias.get(header[i].trim());
            if (key != null) map.put(key, i);
        }
        if (!map.containsKey("studentNo") || !map.containsKey("realName") || !map.containsKey("username")) {
            throw new BizException(400, "CSV 表头须包含「学号,姓名,登录账号」，请使用下载的标准模板");
        }
        return map;
    }

    private static String getCell(String[] cells, Integer idx) {
        return idx == null || idx >= cells.length ? "" : cells[idx];
    }

    private static boolean isBlankRow(String[] cells) {
        for (String c : cells) if (!c.trim().isEmpty()) return false;
        return true;
    }

    private static String normalizeGender(String s) {
        if ("男".equals(s)) return Dict.Gender.M;
        if ("女".equals(s)) return Dict.Gender.F;
        if ("其他".equals(s)) return Dict.Gender.OTHER;
        return s;
    }

    private static long num(Map<String, Object> row, String key) {
        Object v = row == null ? null : row.get(key);
        return v instanceof Number n ? n.longValue() : 0L;
    }

    private static String clean(String s) {
        return s == null ? "" : s.trim();
    }

    private static String cleanToNull(String s) {
        String t = clean(s);
        return t.isEmpty() ? null : t;
    }
}
