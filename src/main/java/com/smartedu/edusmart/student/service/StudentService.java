package com.smartedu.edusmart.student.service;

import com.smartedu.edusmart.common.dto.UserVO;
import com.smartedu.edusmart.common.exception.BizException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
public class StudentService {
    private final JdbcTemplate db;
    public StudentService(JdbcTemplate db){this.db=db;}

    public Map<String,Object> homeSummary(UserVO user){requireStudent(user);Map<String,Object> data=new LinkedHashMap<>();data.put("user",user);data.put("modules",List.of("课程学习","作业提交","在线考试","课程 AI 助教","在线实验与评测","知识图谱","个人中心"));return data;}

    public List<Map<String,Object>> labs(UserVO u){requireStudent(u);return db.queryForList("SELECT l.experiment_id AS id,l.title,l.description,l.code_template,l.language,l.deadline,l.max_score,COALESCE((SELECT s.status FROM lab_submission s WHERE s.experiment_id=l.experiment_id AND s.student_id=? ORDER BY s.submit_time DESC LIMIT 1),'NOT_SUBMITTED') AS submission_status,(SELECT s.score FROM lab_submission s WHERE s.experiment_id=l.experiment_id AND s.student_id=? ORDER BY s.submit_time DESC LIMIT 1) AS score,(SELECT s.teacher_feedback FROM lab_submission s WHERE s.experiment_id=l.experiment_id AND s.student_id=? ORDER BY s.submit_time DESC LIMIT 1) AS teacher_feedback,(SELECT s.review_status FROM lab_submission s WHERE s.experiment_id=l.experiment_id AND s.student_id=? ORDER BY s.submit_time DESC LIMIT 1) AS review_status FROM lab_experiment l JOIN lab_experiment_class lc USING(experiment_id) JOIN edu_class_student cs USING(class_id) WHERE cs.user_id=? ORDER BY l.deadline",u.userId(),u.userId(),u.userId(),u.userId(),u.userId());}

    @Transactional
    public Map<String,Object> submitLab(UserVO u,long experimentId,Map<String,Object> body){requireStudent(u);String code=Objects.toString(body.get("code"),"").trim();if(code.isEmpty())throw new BizException(400,"代码不能为空");Integer allowed=db.queryForObject("SELECT count(*) FROM lab_experiment l JOIN lab_experiment_class lc USING(experiment_id) JOIN edu_class_student cs USING(class_id) WHERE l.experiment_id=? AND cs.user_id=? AND l.deadline>=NOW()",Integer.class,experimentId,u.userId());if(allowed==null||allowed==0)throw new BizException(404,"实验不存在、未分配给你或已截止");String language=db.queryForObject("SELECT language::text FROM lab_experiment WHERE experiment_id=?",String.class,experimentId);db.update("INSERT INTO lab_submission(experiment_id,student_id,code_text,language,status) VALUES(?,?,?,CAST(? AS enum_language),'PENDING')",experimentId,u.userId(),code,language);db.update("INSERT INTO sys_notification(sender_id,title,content,target_user_id,biz_type,biz_id,jump_url) SELECT ?,?, ?,teacher_id,'LAB_SUBMITTED',experiment_id,? FROM lab_experiment WHERE experiment_id=?",u.userId(),"收到实验代码提交",u.realName()+" 提交了实验代码，请检查并反馈。","/teacher/workspace.html?tab=labs",experimentId);db.update("INSERT INTO sys_user_notification(notification_id,user_id) SELECT currval(pg_get_serial_sequence('sys_notification','notification_id')),teacher_id FROM lab_experiment WHERE experiment_id=? ON CONFLICT DO NOTHING",experimentId);return Map.of("submitted",true,"message","代码已提交，等待教师评测");}

    @Transactional
    public Map<String,Object> submitHomework(UserVO u,long homeworkId,Map<String,Object>b){requireStudent(u);String content=Objects.toString(b.get("content"),"").trim();if(content.isEmpty())throw new BizException(400,"提交内容不能为空");Map<String,Object> hw;try{hw=db.queryForMap("SELECT homework_id,class_id,teacher_id,title,allow_resubmit FROM hw_homework WHERE homework_id=? AND deadline>=NOW()",homeworkId);}catch(Exception e){throw new BizException(404,"作业不存在或已截止");}Integer member=db.queryForObject("SELECT count(*) FROM edu_class_student WHERE class_id=? AND user_id=?",Integer.class,hw.get("class_id"),u.userId());if(member==null||member==0)throw new BizException(403,"当前账号不属于该作业班级");Integer existing=db.queryForObject("SELECT count(*) FROM hw_submission WHERE homework_id=? AND student_id=?",Integer.class,homeworkId,u.userId());if(existing!=null&&existing>0&&!Boolean.TRUE.equals(hw.get("allow_resubmit")))throw new BizException(400,"该作业不允许重复提交");db.update("INSERT INTO hw_submission(homework_id,student_id,content_text) VALUES(?,?,?) ON CONFLICT(homework_id,student_id) DO UPDATE SET content_text=EXCLUDED.content_text,submit_count=hw_submission.submit_count+1,submit_time=NOW(),status='SUBMITTED'",homeworkId,u.userId(),content);db.update("INSERT INTO sys_notification(sender_id,title,content,target_user_id,biz_type,biz_id,jump_url) VALUES(?,?,?,?,'HOMEWORK_SUBMITTED',?,?)",u.userId(),"收到作业提交："+hw.get("title"),u.realName()+" 已提交作业「"+hw.get("title")+"」。",hw.get("teacher_id"),homeworkId,"/teacher/workspace.html?tab=notifications");db.update("INSERT INTO sys_user_notification(notification_id,user_id) SELECT currval(pg_get_serial_sequence('sys_notification','notification_id')),? ON CONFLICT DO NOTHING",hw.get("teacher_id"));return Map.of("submitted",true);}

    private void requireStudent(UserVO u){if(!"STUDENT".equals(u.roleCode()))throw new BizException(403,"仅学生可访问学生端数据");}
}
