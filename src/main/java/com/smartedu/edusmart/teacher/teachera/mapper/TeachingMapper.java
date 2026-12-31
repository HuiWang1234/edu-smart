package com.smartedu.edusmart.teacher.teachera.mapper;

import org.apache.ibatis.annotations.*;
import java.util.*;

@Mapper
public interface TeachingMapper {
    @Select("""
        select c.*, u.real_name, coalesce(string_agg(b.class_name,'、' order by b.class_id),'') as classes,
          coalesce(string_agg(b.class_id::text,','),'') as class_ids
        from edu_course c join sys_user u on u.user_id=c.teacher_id
        left join edu_course_class l using(course_id) left join edu_class b using(class_id)
        where c.teacher_id=#{teacher} and strpos(lower(c.course_name),lower(#{keyword}))>0
        group by c.course_id,u.real_name order by c.course_id desc
        """)
    List<Map<String,Object>> courses(long teacher,String keyword);

    @Select("""
        with work as (
          select h.*,c.course_name,b.class_name,
            case when now()<start_time then '未开始' when now()>=deadline then '已截止' else '进行中' end as phase
          from hw_homework h join edu_course c using(course_id) join edu_class b using(class_id)
          where h.teacher_id=#{teacher} and c.teacher_id=#{teacher}
          and (#{course}=0 or h.course_id=#{course}) and (#{groupId}=0 or h.class_id=#{groupId})
        )
        select w.*,n.total,n.submitted,n.graded from work w
        cross join lateral (
          select count(*) total,count(s.submission_id) submitted,count(s.score) graded
          from edu_class_student a left join hw_submission s
            on s.homework_id=w.homework_id and s.student_id=a.user_id
          where a.class_id=w.class_id
        ) n where #{phase}='' or w.phase=#{phase} order by deadline desc
        """)
    List<Map<String,Object>> homework(long teacher,long course,long groupId,String phase);
}
