package com.smartedu.edusmart.admin.controller;

import com.smartedu.edusmart.admin.dto.*;
import com.smartedu.edusmart.admin.service.AdminClassService;
import com.smartedu.edusmart.common.dto.ApiResponse;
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

/** 管理员端：班级与学生管理 */
@RestController
@RequestMapping("/api/admin/class")
@RequiredArgsConstructor
public class AdminClassController {

    private final AdminClassService classService;

    @GetMapping("/options")
    public ApiResponse<ClassOptionsVO> options(HttpSession session) {
        SessionContext.requireAdmin(session);
        return ApiResponse.ok(classService.options());
    }

    @GetMapping("/stats")
    public ApiResponse<Map<String, Object>> stats(HttpSession session) {
        SessionContext.requireAdmin(session);
        return ApiResponse.ok(classService.stats());
    }

    @GetMapping("/list")
    public ApiResponse<List<ClassGroupVO>> list(@RequestParam(required = false) String grade,
                                                @RequestParam(required = false) String major,
                                                @RequestParam(required = false) String keyword,
                                                HttpSession session) {
        SessionContext.requireAdmin(session);
        return ApiResponse.ok(classService.listGrouped(grade, major, keyword));
    }

    @GetMapping("/{classId}/detail")
    public ApiResponse<ClassDetailVO> detail(@PathVariable Long classId, HttpSession session) {
        SessionContext.requireAdmin(session);
        return ApiResponse.ok(classService.detail(classId));
    }

    @PostMapping("/create")
    public ApiResponse<ClassVO> create(@RequestBody ClassCreateRequest req, HttpSession session) {
        SessionContext.requireAdmin(session);
        return ApiResponse.ok("班级已创建", classService.create(req));
    }

    @PostMapping("/{classId}/students")
    public ApiResponse<ClassStudentVO> addStudent(@PathVariable Long classId,
                                                  @RequestBody ClassStudentAddRequest req,
                                                  HttpSession session) {
        SessionContext.requireAdmin(session);
        return ApiResponse.ok("学生已加入班级", classService.addStudent(classId, req));
    }

    @DeleteMapping("/{classId}/students/{userId}")
    public ApiResponse<Void> removeStudent(@PathVariable Long classId,
                                           @PathVariable Long userId,
                                           HttpSession session) {
        SessionContext.requireAdmin(session);
        classService.removeStudent(classId, userId);
        return ApiResponse.ok("已从班级名单移除", null);
    }

    @GetMapping("/{classId}/export")
    public ResponseEntity<byte[]> export(@PathVariable Long classId, HttpSession session) {
        SessionContext.requireAdmin(session);
        AdminClassService.RosterExport export = classService.exportRoster(classId);
        String encoded = URLEncoder.encode(export.filename(), StandardCharsets.UTF_8).replace("+", "%20");
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encoded)
                .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
                .body(export.csv().getBytes(StandardCharsets.UTF_8));
    }
}
