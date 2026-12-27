package com.smartedu.edusmart.admin.controller;

import com.smartedu.edusmart.admin.dto.ImportResultVO;
import com.smartedu.edusmart.admin.dto.StudentAccountVO;
import com.smartedu.edusmart.admin.dto.StudentAccountRequest;
import com.smartedu.edusmart.admin.mapper.AdminClassMapper;
import com.smartedu.edusmart.admin.service.AdminStudentService;
import com.smartedu.edusmart.common.dto.ApiResponse;
import com.smartedu.edusmart.common.dto.PageResult;
import com.smartedu.edusmart.common.util.SessionContext;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/** 管理员端：学生账号维护（全校档案、初始建号、调班、CSV 批量导入） */
@RestController
@RequestMapping("/api/admin/student")
@RequiredArgsConstructor
public class AdminStudentController {

    private final AdminStudentService studentService;
    private final AdminClassMapper classMapper;

    @GetMapping("/list")
    public ApiResponse<PageResult<StudentAccountVO>> list(@RequestParam(required = false) String keyword,
                                                          @RequestParam(required = false) String classId,
                                                          @RequestParam(required = false) String grade,
                                                          @RequestParam(required = false) String status,
                                                          @RequestParam(defaultValue = "1") int page,
                                                          @RequestParam(defaultValue = "10") int size,
                                                          HttpSession session) {
        SessionContext.requireAdmin(session);
        return ApiResponse.ok(studentService.list(keyword, classId, grade, status, page, size));
    }

    @GetMapping("/stats")
    public ApiResponse<Map<String, Object>> stats(HttpSession session) {
        SessionContext.requireAdmin(session);
        return ApiResponse.ok(studentService.stats());
    }

    @GetMapping("/{userId}")
    public ApiResponse<StudentAccountVO> detail(@PathVariable Long userId, HttpSession session) {
        SessionContext.requireAdmin(session);
        return ApiResponse.ok(studentService.detail(userId));
    }

    @GetMapping("/classes")
    public ApiResponse<List<Map<String, Object>>> classes(HttpSession session) {
        SessionContext.requireAdmin(session);
        List<Map<String, Object>> options = classMapper.listClasses(null, null, null).stream()
                .map(c -> Map.<String, Object>of(
                        "classId", c.getClassId(),
                        "className", c.getClassName(),
                        "grade", c.getGrade(),
                        "major", c.getMajor()))
                .toList();
        return ApiResponse.ok(options);
    }

    @GetMapping("/template")
    public ResponseEntity<byte[]> template(HttpSession session) {
        SessionContext.requireAdmin(session);
        String name = URLEncoder.encode("学生账号导入模板.csv", StandardCharsets.UTF_8).replace("+", "%20");
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + name)
                .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
                .body(studentService.templateCsv().getBytes(StandardCharsets.UTF_8));
    }

    @PostMapping("/import")
    public ApiResponse<ImportResultVO> importCsv(@RequestBody Map<String, String> body,
                                                 HttpSession session) {
        SessionContext.requireAdmin(session);
        ImportResultVO result = studentService.importCsv(body.get("csvText"));
        return ApiResponse.ok("导入完成：成功 " + result.getSuccess() + " 条，失败 " + result.getFail() + " 条", result);
    }

    @PostMapping
    public ApiResponse<StudentAccountVO> create(@RequestBody StudentAccountRequest req, HttpSession session) {
        SessionContext.requireAdmin(session);
        return ApiResponse.ok("学生账号已创建", studentService.create(req));
    }

    @PutMapping("/{userId}")
    public ApiResponse<StudentAccountVO> update(@PathVariable Long userId,
                                                @RequestBody StudentAccountRequest req,
                                                HttpSession session) {
        SessionContext.requireAdmin(session);
        return ApiResponse.ok("学生档案已保存", studentService.update(userId, req));
    }
}
