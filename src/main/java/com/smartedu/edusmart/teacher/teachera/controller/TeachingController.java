package com.smartedu.edusmart.teacher.teachera.controller;

import com.smartedu.edusmart.common.dto.ApiResponse;
import com.smartedu.edusmart.common.exception.BizException;
import com.smartedu.edusmart.common.util.SessionContext;
import com.smartedu.edusmart.teacher.teachera.service.TeachingService;
import com.smartedu.edusmart.teacher.teachera.dto.TeachingRequests.*;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.dao.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/teacher")
@RequiredArgsConstructor
public class TeachingController {
    private final TeachingService service;
    private final HttpSession session;
    private static final Path FILES=Path.of(System.getProperty("user.home"),".eduhub","homework");
    private static final String URL="/api/teacher/homework/files/";
    private long teacher(){return SessionContext.requireTeacher(session).userId();}

    @GetMapping("/course/overview")
    public ApiResponse<?> overview(@RequestParam(defaultValue="") String keyword,
        @RequestParam(defaultValue="0") long course,@RequestParam(defaultValue="0") long groupId,
        @RequestParam(defaultValue="") String phase){
        return ApiResponse.ok(service.overview(teacher(),keyword,course,groupId,phase));
    }
    @GetMapping("/course/{course}")
    public ApiResponse<?> detail(@PathVariable long course){
        return ApiResponse.ok(service.courseDetail(teacher(),course));
    }
    @PostMapping("/course/{course}")
    public ApiResponse<?> saveCourse(@PathVariable long course,@RequestBody Course data){
        return ApiResponse.ok(service.saveCourse(teacher(),course,data));
    }
    @DeleteMapping("/course/{course}")
    public ApiResponse<?> remove(@PathVariable long course){
        service.deleteCourse(teacher(),course);
        return ApiResponse.ok(null);
    }
    @PostMapping("/qb/{course}/types/{type}")
    public ApiResponse<?> type(@PathVariable long course,@PathVariable long type,@RequestBody Type data){
        service.saveType(teacher(),course,type,data);
        return ApiResponse.ok(null);
    }
    @DeleteMapping("/qb/{course}/types/{type}")
    public ApiResponse<?> deleteType(@PathVariable long course,@PathVariable long type){
        service.deleteTypes(teacher(),course,List.of(type));
        return ApiResponse.ok(null);
    }
    @PostMapping("/qb/{course}/types/add")
    public ApiResponse<?> addTypes(@PathVariable long course,@RequestBody List<String> codes){
        service.addTypes(teacher(),course,codes);
        return ApiResponse.ok(null);
    }
    @PostMapping("/qb/{course}/types/remove")
    public ApiResponse<?> deleteTypes(@PathVariable long course,@RequestBody List<Long> ids){
        service.deleteTypes(teacher(),course,ids);
        return ApiResponse.ok(null);
    }
    @PostMapping("/qb/{course}/questions/{key}")
    public ApiResponse<?> questions(@PathVariable long course,@PathVariable long key,@RequestBody List<Question> rows){
        service.saveQuestions(teacher(),course,key,rows);
        return ApiResponse.ok(null);
    }
    @PostMapping("/qb/{course}/batch")
    public ApiResponse<?> batch(@PathVariable long course,@RequestParam boolean delete,@RequestBody Batch data){
        service.batch(teacher(),course,data,delete);
        return ApiResponse.ok(null);
    }

    @PostMapping(value="/homework",consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<?> publish(@RequestParam long course,@RequestParam long groupId,
        @RequestParam String title,@RequestParam String requirement,@RequestParam OffsetDateTime start,
        @RequestParam OffsetDateTime deadline,@RequestParam(required=false) MultipartFile file,
        @RequestHeader("X-Teaching") String source) throws IOException {
        long teacher=teacher();
        Path path=null;
        String url=null,name=null;
        if(file!=null && !file.isEmpty()){
            name=file.getOriginalFilename();
            if(name==null || name.length()>255 || name.matches("(?s).*[\\p{Cntrl}/\\\\].*"))
                throw new BizException(400,"请检查文件名");
            Files.createDirectories(FILES);
            String key=UUID.randomUUID().toString();
            path=FILES.resolve(key);
            url=URL+key;
        }
        try{
            if(path!=null) file.transferTo(path);
            return ApiResponse.ok(service.publish(teacher,new Work(course,groupId,title,requirement,start,deadline,url,name)));
        }catch(IOException|RuntimeException ex){
            if(path!=null) Files.deleteIfExists(path);
            throw ex;
        }
    }
    @GetMapping({"/homework/files/{key}", "/teaching/files/{key}"})
    public ResponseEntity<FileSystemResource> download(@PathVariable UUID key, jakarta.servlet.http.HttpServletRequest request){
        var user=SessionContext.requireUser(session);
        String prefix=request.getServletPath().startsWith("/api/teacher/teaching/") ? "/api/teacher/teaching/files/" : URL;
        String name=service.filename(user.userId(),user.roleCode(),prefix+key);
        var file=new FileSystemResource(FILES.resolve(key.toString()));
        if(!file.exists()) throw new BizException(404,"当前服务器没有该附件");
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM)
            .header("X-Content-Type-Options","nosniff")
            .header("Content-Disposition",ContentDisposition.attachment().filename(name,StandardCharsets.UTF_8).build().toString())
            .body(file);
    }
    @GetMapping("/homework/{key}")
    public ApiResponse<?> roster(@PathVariable long key){
        return ApiResponse.ok(service.roster(teacher(),key));
    }
    @PostMapping(value="/homework/{key}/remind",consumes=MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<?> remind(@PathVariable long key){
        return ApiResponse.ok(service.notifyStudents(teacher(),key,true));
    }
    @PostMapping("/homework/grades/{key}")
    public ApiResponse<?> grade(@PathVariable long key,@RequestBody Grade data){
        service.grade(teacher(),key,data);
        return ApiResponse.ok(null);
    }
    @ExceptionHandler(DuplicateKeyException.class)
    public ApiResponse<?> duplicate(){
        return ApiResponse.fail(400,"课程编号或该课程的题型已存在");
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ApiResponse<?> conflict(){
        return ApiResponse.fail(400,"数据格式错误或记录仍有关联，请检查题型、难度及引用关系");
    }
    @ExceptionHandler({org.springframework.http.converter.HttpMessageNotReadableException.class,
        org.springframework.web.bind.ServletRequestBindingException.class,
        org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class})
    public ApiResponse<?> invalid(){
        return ApiResponse.fail(400,"请检查提交的字段、时间及导入格式");
    }
}
