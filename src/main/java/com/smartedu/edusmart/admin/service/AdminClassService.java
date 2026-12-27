package com.smartedu.edusmart.admin.service;

import com.smartedu.edusmart.admin.dto.*;
import com.smartedu.edusmart.admin.mapper.AdminClassMapper;
import com.smartedu.edusmart.common.constant.Dict;
import com.smartedu.edusmart.common.entity.EduClass;
import com.smartedu.edusmart.common.entity.EduClassStudent;
import com.smartedu.edusmart.common.entity.SysUser;
import com.smartedu.edusmart.common.exception.BizException;
import com.smartedu.edusmart.common.mapper.EduClassMapper;
import com.smartedu.edusmart.common.mapper.EduClassStudentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 管理员端「班级与学生」：按年级与专业分组展示、详情、创建、
 * 按学号手动关联学生与移除、班级名单 CSV 导出。
 */
@Service
@RequiredArgsConstructor
public class AdminClassService {

    private final AdminClassMapper classMapper;
    private final EduClassMapper baseClassMapper;
    private final EduClassStudentMapper classStudentMapper;

    /** 班级列表按「年级 + 专业」两级分组返回 */
    public List<ClassGroupVO> listGrouped(String grade, String major, String keyword) {
        List<ClassVO> classes = classMapper.listClasses(cleanToNull(grade), cleanToNull(major), cleanToNull(keyword));
        Map<String, List<ClassVO>> grouped = new LinkedHashMap<>();
        for (ClassVO c : classes) {
            String key = (c.getGrade() == null ? "未分年级" : c.getGrade())
                    + "\u0000" + (c.getMajor() == null ? "未分专业" : c.getMajor());
            grouped.computeIfAbsent(key, k -> new ArrayList<>()).add(c);
        }
        List<ClassGroupVO> result = new ArrayList<>();
        for (Map.Entry<String, List<ClassVO>> entry : grouped.entrySet()) {
            String[] parts = entry.getKey().split("\u0000", 2);
            List<ClassVO> groupClasses = entry.getValue();
            long studentCount = groupClasses.stream().mapToLong(ClassVO::getStudentCount).sum();
            ClassGroupVO group = new ClassGroupVO();
            group.setGrade(parts[0]);
            group.setMajor(parts[1]);
            group.setStudentCount(studentCount);
            group.setClasses(groupClasses);
            result.add(group);
        }
        return result;
    }

    public Map<String, Object> stats() {
        return classMapper.stats();
    }

    /** 创建/筛选表单选项：已有年级、专业与可关联的教师账号 */
    public ClassOptionsVO options() {
        ClassOptionsVO vo = new ClassOptionsVO();
        vo.setGrades(classMapper.listGrades());
        vo.setMajors(classMapper.listMajors());
        List<ClassOptionsVO.TeacherOption> teachers = new ArrayList<>();
        for (Map<String, Object> row : classMapper.listTeacherOptions()) {
            ClassOptionsVO.TeacherOption t = new ClassOptionsVO.TeacherOption();
            t.setUserId(((Number) row.get("user_id")).longValue());
            t.setUsername((String) row.get("username"));
            t.setRealName((String) row.get("real_name"));
            teachers.add(t);
        }
        vo.setTeachers(teachers);
        return vo;
    }

    /** 班级详情：基本信息 + 学生名单 + 关联课程 */
    public ClassDetailVO detail(Long classId) {
        ClassVO basic = requireClass(classId);
        ClassDetailVO vo = new ClassDetailVO();
        vo.setBasic(basic);
        vo.setStudents(classMapper.listStudents(classId));
        vo.setCourses(classMapper.listCourses(classId));
        return vo;
    }

    @Transactional
    public ClassVO create(ClassCreateRequest req) {
        if (req == null) throw new BizException(400, "请求参数不能为空");
        String className = clean(req.className());
        String grade = clean(req.grade());
        String major = clean(req.major());
        if (className.isEmpty() || className.length() > 100) {
            throw new BizException(400, "班级名称不能为空且不超过 100 个字符");
        }
        if (grade.isEmpty() || grade.length() > 32) {
            throw new BizException(400, "请选择或填写年级（不超过 32 个字符）");
        }
        if (major.isEmpty() || major.length() > 64) {
            throw new BizException(400, "请选择或填写专业（不超过 64 个字符）");
        }
        if (req.headTeacherId() == null) {
            throw new BizException(400, "请关联班主任教师账号");
        }
        SysUser teacher = classMapper.findUserWithRoleById(req.headTeacherId());
        if (teacher == null || !Dict.RoleCode.TEACHER.equals(teacher.getRoleCode())) {
            throw new BizException(400, "班主任须关联已存在的教师账号");
        }
        if (!Dict.UserStatus.ACTIVE.equals(teacher.getStatus())
                || !Dict.AuditStatus.APPROVED.equals(teacher.getAuditStatus())) {
            throw new BizException(400, "班主任账号须为「正常 + 已通过审核」状态");
        }
        if (classMapper.findByNaturalKey(className, grade, major) != null) {
            throw new BizException(400, "该年级专业下已存在同名班级：" + className);
        }
        EduClass entity = new EduClass();
        entity.setClassName(className);
        entity.setGrade(grade);
        entity.setMajor(major);
        entity.setHeadTeacherId(req.headTeacherId());
        entity.setFoundedAt(req.foundedAt());
        baseClassMapper.insert(entity);
        return classMapper.findClassById(entity.getClassId());
    }

    /** 按学号手动添加学生到班级；一个学生仅归属一个行政班 */
    @Transactional
    public ClassStudentVO addStudent(Long classId, ClassStudentAddRequest req) {
        requireClass(classId);
        if (req == null || clean(req.studentNo()).isEmpty()) {
            throw new BizException(400, "请填写学生学号");
        }
        String studentNo = clean(req.studentNo());
        SysUser student = classMapper.findUserByStudentNo(studentNo);
        if (student == null) {
            throw new BizException(404, "未找到学号为 " + studentNo + " 的学生账号");
        }
        if (!Dict.RoleCode.STUDENT.equals(student.getRoleCode())) {
            throw new BizException(400, "学号 " + studentNo + " 对应的账号不是学生角色");
        }
        if (!Dict.UserStatus.ACTIVE.equals(student.getStatus())
                || !Dict.AuditStatus.APPROVED.equals(student.getAuditStatus())) {
            throw new BizException(400, "该学生账号未启用或未通过审核，无法加入班级");
        }
        ClassVO current = classMapper.findClassOfUser(student.getUserId());
        if (current != null) {
            if (Objects.equals(current.getClassId(), classId)) {
                throw new BizException(400, "该学生已在本班级名单中");
            }
            throw new BizException(400, "该学生已属于「" + current.getClassName()
                    + "」，请先从原班级移除后再添加");
        }
        EduClassStudent link = new EduClassStudent();
        link.setClassId(classId);
        link.setUserId(student.getUserId());
        classStudentMapper.insert(link);
        return classMapper.listStudents(classId).stream()
                .filter(s -> Objects.equals(s.getUserId(), student.getUserId()))
                .findFirst()
                .orElse(null);
    }

    @Transactional
    public void removeStudent(Long classId, Long userId) {
        requireClass(classId);
        if (userId == null) throw new BizException(400, "缺少学生用户 ID");
        int rows = classMapper.deleteClassStudent(classId, userId);
        if (rows == 0) {
            throw new BizException(400, "该学生不在本班级名单中");
        }
    }

    /** 导出班级学生名单（UTF-8 BOM CSV，Excel 直接打开不乱码） */
    public RosterExport exportRoster(Long classId) {
        ClassVO basic = requireClass(classId);
        List<ClassStudentVO> students = classMapper.listStudents(classId);
        StringBuilder csv = new StringBuilder("\uFEFF");
        csv.append(csvRow("班级名称", "年级", "专业", "学号", "姓名", "登录账号",
                "性别", "手机号", "邮箱", "账号状态", "审核状态"));
        for (ClassStudentVO s : students) {
            csv.append(csvRow(
                    basic.getClassName(), basic.getGrade(), basic.getMajor(),
                    s.getStudentNo(), s.getRealName(), s.getUsername(),
                    genderText(s.getGender()), s.getPhone(), s.getEmail(),
                    statusText(s.getStatus()), auditText(s.getAuditStatus())));
        }
        String fileName = "班级名单_" + basic.getClassName().replaceAll("[\\\\/:*?\"<>|]", "_") + ".csv";
        return new RosterExport(fileName, csv.toString());
    }

    public record RosterExport(String filename, String csv) {
    }

    private ClassVO requireClass(Long classId) {
        if (classId == null) throw new BizException(400, "缺少班级 ID");
        ClassVO c = classMapper.findClassById(classId);
        if (c == null) throw new BizException(404, "班级不存在");
        return c;
    }

    private static String csvRow(String... cells) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cells.length; i++) {
            if (i > 0) sb.append(',');
            String v = cells[i] == null ? "" : cells[i];
            // 防止表格软件将单元格内容解释为公式
            if (!v.isEmpty() && "=+-@".indexOf(v.charAt(0)) >= 0) v = "'" + v;
            sb.append('"').append(v.replace("\"", "\"\"")).append('"');
        }
        return sb.append("\r\n").toString();
    }

    private static String genderText(String gender) {
        if (Dict.Gender.M.equals(gender)) return "男";
        if (Dict.Gender.F.equals(gender)) return "女";
        return gender == null ? "" : gender;
    }

    private static String statusText(String status) {
        return Dict.UserStatus.ACTIVE.equals(status) ? "正常"
                : (Dict.UserStatus.DISABLED.equals(status) ? "已停用" : (status == null ? "" : status));
    }

    private static String auditText(String status) {
        return Dict.AuditStatus.APPROVED.equals(status) ? "已通过"
                : (Dict.AuditStatus.PENDING.equals(status) ? "待审核"
                : (Dict.AuditStatus.REJECTED.equals(status) ? "已驳回" : (status == null ? "" : status)));
    }

    private static String clean(String s) {
        return s == null ? "" : s.trim();
    }

    private static String cleanToNull(String s) {
        String t = clean(s);
        return t.isEmpty() || "ALL".equals(t) ? null : t;
    }
}
