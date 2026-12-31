package com.smartedu.edusmart.teacher.teachera.service;

import com.smartedu.edusmart.common.exception.BizException;
import com.smartedu.edusmart.teacher.teachera.mapper.TeachingMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.HtmlUtils;
import tools.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import com.smartedu.edusmart.teacher.teachera.dto.TeachingRequests.*;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional
public class TeachingService {
    private final JdbcTemplate db;
    private final TeachingMapper mapper;
    private final ObjectMapper json;

    private enum Category {
        SINGLE_CHOICE("单选题", "单项选择题"),
        MULTIPLE_CHOICE("多选题", "多项选择题"),
        TRUE_FALSE("判断题", "是非题"),
        FILL_BLANK("填空题", "填空"),
        SHORT_ANSWER("简答题", "简答"),
        PROGRAMMING("编程题", "程序设计题");

        final List<String> labels;
        Category(String... names) { labels = List.of(names); }
    }
    private static final Map<String, List<String>> TYPE_NAMES = new LinkedHashMap<>();
    static {
        for (Category category : Category.values()) TYPE_NAMES.put(category.name(), category.labels);
    }

    private static void check(boolean ok,String message){
        if(!ok) throw new BizException(400,message);
    }
    private static String required(String value,int limit){
        check(value!=null && !value.isBlank() && value.length()<=limit,"请检查必填内容及长度，最多 "+limit+" 字");
        return value.strip();
    }
    private long id(String sql,Object... args){
        Long result=db.query(sql,rs-> {return rs.next()?rs.getLong(1):null;},args);
        if(result==null) throw new BizException(404,"记录不存在或无权访问");
        return result;
    }
    private void own(long teacher,long course){
        id("select course_id from edu_course where teacher_id=? and course_id=? for update",teacher,course);
    }

    public Object overview(long teacher,String keyword,long course,long groupId,String phase){
        return Map.of("courses",mapper.courses(teacher,keyword),
            "classes",db.queryForList("select class_id,class_name,grade,major from edu_class order by class_id"),
            "work",mapper.homework(teacher,course,groupId,phase));
    }

    public Object courseDetail(long teacher,long course){
        own(teacher,course);
        return Map.of("exams",db.queryForList("select name,start_time from exam_exam where course_id=? order by start_time desc",course),
            "typeNames",TYPE_NAMES,
            "types",db.queryForList("select * from qb_question_type where course_id=? order by sort_order,type_id",course),
            "knowledge",db.queryForList("select knowledge_id,name from kg_knowledge where course_id=? order by sort_order,knowledge_id",course),
            "questions",db.queryForList("""
                select q.question_id,q.type_id,q.stem,q.options_json::text as options,q.answer,q.analysis,
                q.difficulty::text,coalesce(string_agg(k.knowledge_id::text,','),'') knowledge
                from qb_question q left join kg_question_knowledge k using(question_id)
                where q.course_id=? group by q.question_id order by q.question_id desc
                """,course));
    }

    // Only attribute-free formatting tags survive, including pasted content.
    static String richText(String html){
        return HtmlUtils.htmlEscape(HtmlUtils.htmlUnescape(Objects.toString(html,"")))
            .replaceAll("&lt;(/?(?:b|i|u|strong|em|p|div|br|ul|ol|li|h3))&gt;","<$1>");
    }

    public long saveCourse(long teacher,long course,Course input){
        String name=required(input.name(),150);
        check(Set.of("DRAFT","PUBLISHED","CLOSED").contains(required(input.status(),12)),"课程状态无效");
        // The shared deployment uses lifecycle names, the original SQL uses publication names.
        boolean lifecycle=Boolean.TRUE.equals(db.queryForObject(
            "select 'IN_PROGRESS'=any(enum_range(null::enum_course_status)::text[])",Boolean.class));
        String status=lifecycle ? switch(input.status()){
            case "DRAFT" -> "NOT_STARTED";
            case "PUBLISHED" -> "IN_PROGRESS";
            default -> "FINISHED";
        } : input.status();
        if(course==0) course=id("insert into edu_course(course_name,teacher_id,status) values(?,?,?::enum_course_status) returning course_id",name,teacher,status);
        own(teacher,course);
        db.update("""
            update edu_course set course_name=?,course_code=nullif(trim(?),''),outline=?,description_html=?,
            status=?::enum_course_status,updated_at=now() where course_id=?
            """,name,input.code(),input.outline(),richText(input.intro()),status,course);
        check(input.classes()!=null,"缺少班级列表");
        db.update("delete from edu_course_class where course_id=?",course);
        for(long group:input.classes())
            db.update("insert into edu_course_class(course_id,class_id) values(?,?)",course,group);
        return course;
    }
    public void deleteCourse(long teacher,long course){
        own(teacher,course);
        check(id("""
            select count(*) from (
              select course_id from hw_homework union all select course_id from exam_exam
              union all select course_id from qb_question union all select course_id from kg_chapter
              union all select course_id from lab_experiment union all select course_id from edu_course_material
            ) linked where course_id=?
            """,course)==0,"课程已有教学数据，请改为已结课，避免级联删除");
        db.update("delete from edu_course where course_id=?",course);
    }

    public void saveType(long teacher,long course,long type,Type input){
        own(teacher,course);
        String name=required(input.name(),64);
        if(type==0) {
            insertType(course,input.code(),name);
            return;
        }
        // Never trust a submitted category when renaming an existing type.
        String code=db.query("select type_code from qb_question_type where course_id=? and type_id=? for update",
            rs->{return rs.next()?rs.getString(1):null;},course,type);
        check(code!=null,"题型不存在");
        check(TYPE_NAMES.containsKey(code) && TYPE_NAMES.get(code).contains(name),"请选择该类别允许的名称");
        db.update("update qb_question_type set type_name=? where course_id=? and type_id=?",name,course,type);
    }
    private void insertType(long course,String code,String name){
        check(TYPE_NAMES.containsKey(code) && TYPE_NAMES.get(code).contains(name),"题型类别与名称不匹配");
        db.update("insert into qb_question_type(course_id,type_name,type_code) values(?,?,?::enum_question_type_code)",course,name,code);
    }
    public void addTypes(long teacher,long course,List<String> codes){
        own(teacher,course);
        check(!codes.isEmpty() && codes.size()<=TYPE_NAMES.size() && new HashSet<>(codes).size()==codes.size(),
            "请选择不重复的题型");
        for(String code:codes){
            check(TYPE_NAMES.containsKey(code),"不支持的题型");
            insertType(course,code,TYPE_NAMES.get(code).get(0));
        }
    }
    public void deleteTypes(long teacher,long course,List<Long> ids){
        own(teacher,course);
        check(!ids.isEmpty() && ids.size()<=TYPE_NAMES.size() && new HashSet<>(ids).size()==ids.size(),
            "请选择不重复的空题型");
        for(Long type:ids){
            check(db.update("""
                delete from qb_question_type t where course_id=? and type_id=?
                and not exists(select 1 from qb_question q where q.type_id=t.type_id)
                """,course,type)==1,"选中项中有题型已不存在或已有题目，本次未删除任何题型");
        }
    }

    public void saveQuestions(long teacher,long course,long key,List<Question> rows){
        own(teacher,course);
        check(!rows.isEmpty() && rows.size()<=500 && (key==0 || rows.size()==1),"每次可导入 1–500 道题");
        for(Question q:rows){
            check(q!=null && q.knowledge()!=null && !q.knowledge().contains(null),"题目或知识点格式错误");
            String code=db.query("select type_code from qb_question_type where type_id=? and course_id=?",
                rs->{return rs.next()?rs.getString(1):"";},q.type(),course);
            check(!code.isEmpty(),"请选择本课程题型");
            String options=null;
            if(code.endsWith("_CHOICE")){
                check(q.options()!=null && q.options().size()>=2 && q.options().size()<=26,"选择题需有 2–26 个选项");
                int index=0;
                for(Option o:q.options()){
                    check(o!=null && String.valueOf((char)('A'+index++)).equals(o.key()),"选项应从 A 开始依次编号");
                    required(o.text(),5000);
                }
                options=json.writeValueAsString(q.options());
            }
            long question=id(key==0 ? """
                insert into qb_question(type_id,stem,options_json,answer,analysis,difficulty,teacher_id,course_id)
                values(?,?,?::jsonb,?,?,?::enum_difficulty,?,?) returning question_id
                """ : """
                update qb_question set type_id=?,stem=?,options_json=?::jsonb,answer=?,analysis=?,
                difficulty=?::enum_difficulty,updated_at=now() where question_id=? and course_id=? returning question_id
                """,q.type(),required(q.stem(),50000),options,required(q.answer(),50000),q.analysis(),q.difficulty(),key==0?teacher:key,course);
            db.update("delete from kg_question_knowledge where question_id=?",question);
            for(long k:q.knowledge()) check(db.update("""
                insert into kg_question_knowledge(question_id,knowledge_id)
                select ?,knowledge_id from kg_knowledge where course_id=? and knowledge_id=?
                """,question,course,k)==1,"知识点不属于本课程");
        }
    }
    public void batch(long teacher,long course,Batch batch,boolean delete){
        own(teacher,course);
        check(batch.ids()!=null && !batch.ids().isEmpty(),"请先选择题目");
        for(long q:batch.ids()){
            int n=delete?db.update("delete from qb_question where course_id=? and question_id=?",course,q)
                :db.update("update qb_question set difficulty=?::enum_difficulty,updated_at=now() where course_id=? and question_id=?",batch.difficulty(),course,q);
            check(n==1,"题目不属于本课程");
        }
    }

    public long publish(long teacher,Work w){
        own(teacher,w.course());
        id("select class_id from edu_course_class where course_id=? and class_id=?",w.course(),w.groupId());
        check(w.start()!=null && w.deadline()!=null && w.deadline().isAfter(w.start()),"截止时间应晚于开始时间");
        long work=id("""
            insert into hw_homework(course_id,class_id,teacher_id,title,requirement,start_time,deadline,attachment_url,attachment_name)
            values(?,?,?,?,?,?,?,?,?) returning homework_id
            """,w.course(),w.groupId(),teacher,required(w.title(),200),required(w.requirement(),50000),w.start(),w.deadline(),w.attachment(),w.filename());
        notifyStudents(teacher,work,false);
        return work;
    }

    public int notifyStudents(long teacher,long work,boolean reminder){
        if(reminder) id("select homework_id from hw_homework where teacher_id=? and homework_id=? and start_time<=now() and deadline>now() for update",teacher,work);
        return db.update("""
            with sent as (
              insert into sys_notification(sender_id,title,content,target_user_id,biz_type,biz_id)
              select h.teacher_id,? || h.title,'截止时间：'||to_char(h.deadline at time zone 'Asia/Shanghai','YYYY-MM-DD HH24:MI')||'（北京时间）',
                     a.user_id,'HOMEWORK',h.homework_id
              from hw_homework h join edu_class_student a using(class_id)
              where h.homework_id=? and h.teacher_id=?
              and not exists(select 1 from hw_submission s where s.homework_id=h.homework_id and s.student_id=a.user_id)
              returning notification_id,target_user_id
            )
            insert into sys_user_notification(notification_id,user_id) select * from sent
            """,reminder?"作业催交：":"新作业：",work,teacher);
    }

    public Object roster(long teacher,long work){
        id("select homework_id from hw_homework where teacher_id=? and homework_id=?",teacher,work);
        return db.queryForList("""
            select u.real_name,u.student_no,s.submission_id,s.content_text,s.file_name,s.file_url,
                   s.submit_time,s.score,s.comment,s.status::text
            from hw_homework h join edu_class_student a using(class_id) join sys_user u on u.user_id=a.user_id
            left join hw_submission s on s.student_id=u.user_id and s.homework_id=h.homework_id
            where h.homework_id=? and h.teacher_id=? order by u.student_no,u.user_id
            """,work,teacher);
    }
    public void grade(long teacher,long submission,Grade grade){
        check(grade.score()!=null && grade.score().signum()>=0 && grade.score().compareTo(BigDecimal.valueOf(100))<=0
            && grade.score().scale()<=2,"请输入 0–100 分，最多两位小数");
        id("""
            update hw_submission s set score=?,comment=?,status='GRADED',graded_by=?,graded_at=now()
            from hw_homework h where h.homework_id=s.homework_id and h.teacher_id=? and s.submission_id=?
            returning s.submission_id
            """,grade.score(),grade.comment(),teacher,teacher,submission);
    }
    public String filename(long user,String role,String url){
        String name=db.query("""
            select attachment_name from hw_homework h where attachment_url=? and
            ((?='TEACHER' and teacher_id=?) or (?='STUDENT' and start_time<=now() and
            exists(select 1 from edu_class_student where class_id=h.class_id and user_id=?)))
            """,rs->{return rs.next()?rs.getString(1):null;},url,role,user,role,user);
        if(name==null) throw new BizException(404,"附件不存在或无权查看");
        return name;
    }
}
