-- EduHub 教师端 B 演示数据
-- 前提：已执行 eduhub_init.sql，且存在初始化示例账号 teacher001 / 20240101。
-- 可重复执行；仅插入本脚本标记的演示内容，不删除或覆盖已有业务数据。
-- 建议在本地/测试库运行：psql -d eduhub -f teacher_demo_seed.sql

BEGIN;

DO $$
DECLARE
    v_teacher BIGINT;
    v_student BIGINT;
    v_course BIGINT;
    v_class BIGINT;
    v_type BIGINT;
    v_question BIGINT;
    v_chapter BIGINT;
    v_k1 BIGINT;
    v_k2 BIGINT;
    v_exam_past BIGINT;
    v_exam_future BIGINT;
    v_lab BIGINT;
    v_notice BIGINT;
BEGIN
    SELECT user_id INTO v_teacher FROM sys_user
      WHERE username='teacher001' AND role_id=(SELECT role_id FROM sys_role WHERE role_code='TEACHER');
    IF v_teacher IS NULL THEN
        RAISE EXCEPTION '未找到示例教师 teacher001。请先执行 eduhub_init.sql，或修改本脚本指定教师账号。';
    END IF;
    SELECT user_id INTO v_student FROM sys_user
      WHERE username='20240101' AND role_id=(SELECT role_id FROM sys_role WHERE role_code='STUDENT');

    INSERT INTO edu_course(course_code,course_name,teacher_id,outline,status)
      VALUES('DEMO-TEACHER-B','教师端功能演示课程',v_teacher,'基础算法、程序设计与实验评测','PUBLISHED')
      ON CONFLICT(course_code) DO UPDATE SET course_name=EXCLUDED.course_name
      RETURNING course_id INTO v_course;

    INSERT INTO edu_class(class_name,grade,major,head_teacher_id,founded_at)
      VALUES('教师端演示班','2024级','软件工程',v_teacher,'2024-09-01')
      ON CONFLICT(class_name,grade,major) DO UPDATE SET head_teacher_id=EXCLUDED.head_teacher_id
      RETURNING class_id INTO v_class;
    INSERT INTO edu_course_class(course_id,class_id) VALUES(v_course,v_class) ON CONFLICT DO NOTHING;
    IF v_student IS NOT NULL THEN
      INSERT INTO edu_class_student(class_id,user_id) VALUES(v_class,v_student) ON CONFLICT DO NOTHING;
    END IF;

    INSERT INTO qb_question_type(course_id,type_code,type_name,sort_order)
      VALUES(v_course,'SINGLE_CHOICE','单选题',1) ON CONFLICT(course_id,type_code) DO NOTHING;
    SELECT type_id INTO v_type FROM qb_question_type WHERE course_id=v_course AND type_code='SINGLE_CHOICE';
    SELECT question_id INTO v_question FROM qb_question
      WHERE course_id=v_course AND stem='二分查找适用于哪种数据？' LIMIT 1;
    IF v_question IS NULL THEN
      INSERT INTO qb_question(course_id,type_id,teacher_id,stem,options_json,answer,analysis,difficulty,default_score)
      VALUES(v_course,v_type,v_teacher,'二分查找适用于哪种数据？',
        '[{"key":"A","text":"任意顺序的数据"},{"key":"B","text":"有序数据"},{"key":"C","text":"仅含负数的数据"},{"key":"D","text":"空数据"}]'::jsonb,
        'B','二分查找每轮依赖中间元素与目标值的大小关系，因此输入需要有序。','EASY',5)
      RETURNING question_id INTO v_question;
    END IF;

    INSERT INTO kg_chapter(course_id,chapter_no,chapter_name,description)
      VALUES(v_course,1,'查找算法','线性查找与二分查找的基本概念')
      ON CONFLICT(course_id,chapter_no) DO UPDATE SET chapter_name=EXCLUDED.chapter_name
      RETURNING chapter_id INTO v_chapter;
    SELECT knowledge_id INTO v_k1 FROM kg_knowledge WHERE chapter_id=v_chapter AND name='有序数据' LIMIT 1;
    IF v_k1 IS NULL THEN
      INSERT INTO kg_knowledge(course_id,chapter_id,name,description,difficulty,sort_order)
        VALUES(v_course,v_chapter,'有序数据','元素按规则排列的数据集合，是二分查找的前置条件。','EASY',1)
        RETURNING knowledge_id INTO v_k1;
    END IF;
    SELECT knowledge_id INTO v_k2 FROM kg_knowledge WHERE chapter_id=v_chapter AND name='二分查找' LIMIT 1;
    IF v_k2 IS NULL THEN
      INSERT INTO kg_knowledge(course_id,chapter_id,name,description,difficulty,sort_order)
        VALUES(v_course,v_chapter,'二分查找','每次将查找范围缩小为原来的一半。','MEDIUM',2)
        RETURNING knowledge_id INTO v_k2;
    END IF;
    INSERT INTO kg_relation(course_id,source_knowledge_id,target_knowledge_id,relation_type)
      VALUES(v_course,v_k1,v_k2,'PREREQUISITE') ON CONFLICT DO NOTHING;
    INSERT INTO kg_question_knowledge(question_id,knowledge_id) VALUES(v_question,v_k2) ON CONFLICT DO NOTHING;

    SELECT exam_id INTO v_exam_past FROM exam_exam
      WHERE teacher_id=v_teacher AND course_id=v_course AND name='演示考试（已结束）' LIMIT 1;
    IF v_exam_past IS NULL THEN
      INSERT INTO exam_exam(course_id,teacher_id,name,duration_minutes,start_time,end_time,total_score)
        VALUES(v_course,v_teacher,'演示考试（已结束）',60,NOW()-INTERVAL '3 hours',NOW()-INTERVAL '2 hours',5)
        RETURNING exam_id INTO v_exam_past;
    END IF;
    INSERT INTO exam_class(exam_id,class_id) VALUES(v_exam_past,v_class) ON CONFLICT DO NOTHING;
    INSERT INTO exam_paper_question(exam_id,question_id,score,sort_order)
      VALUES(v_exam_past,v_question,5,1) ON CONFLICT(exam_id,question_id) DO NOTHING;
    INSERT INTO kg_exam_knowledge(exam_id,knowledge_id) VALUES(v_exam_past,v_k2) ON CONFLICT DO NOTHING;
    IF v_student IS NOT NULL THEN
      INSERT INTO exam_submission(exam_id,student_id,start_time,submit_time,status,total_score,objective_score)
        VALUES(v_exam_past,v_student,NOW()-INTERVAL '3 hours',NOW()-INTERVAL '2 hours 20 minutes','SUBMITTED',5,5)
        ON CONFLICT(exam_id,student_id) DO NOTHING;
    END IF;

    SELECT exam_id INTO v_exam_future FROM exam_exam
      WHERE teacher_id=v_teacher AND course_id=v_course AND name='演示考试（未开始）' LIMIT 1;
    IF v_exam_future IS NULL THEN
      INSERT INTO exam_exam(course_id,teacher_id,name,duration_minutes,start_time,end_time,total_score)
        VALUES(v_course,v_teacher,'演示考试（未开始）',45,NOW()+INTERVAL '2 hours',NOW()+INTERVAL '3 hours',5)
        RETURNING exam_id INTO v_exam_future;
    END IF;
    INSERT INTO exam_class(exam_id,class_id) VALUES(v_exam_future,v_class) ON CONFLICT DO NOTHING;
    INSERT INTO exam_paper_question(exam_id,question_id,score,sort_order)
      VALUES(v_exam_future,v_question,5,1) ON CONFLICT(exam_id,question_id) DO NOTHING;
    INSERT INTO kg_exam_knowledge(exam_id,knowledge_id) VALUES(v_exam_future,v_k2) ON CONFLICT DO NOTHING;

    SELECT experiment_id INTO v_lab FROM lab_experiment
      WHERE teacher_id=v_teacher AND course_id=v_course AND title='演示实验：两数求和' LIMIT 1;
    IF v_lab IS NULL THEN
      INSERT INTO lab_experiment(course_id,teacher_id,title,description,code_template,language,time_limit_ms,memory_limit_mb,deadline,max_score)
        VALUES(v_course,v_teacher,'演示实验：两数求和','读取两个整数并输出它们的和。','a, b = map(int, input().split())\n# TODO: 输出两个数的和','PYTHON',2000,256,NOW()+INTERVAL '7 days',100)
        RETURNING experiment_id INTO v_lab;
    END IF;
    INSERT INTO lab_experiment_class(experiment_id,class_id) VALUES(v_lab,v_class) ON CONFLICT DO NOTHING;
    INSERT INTO lab_testcase(experiment_id,case_name,input_data,expected_output,score,is_hidden,sort_order)
      SELECT v_lab,'基础样例','2 3','5',50,FALSE,1
      WHERE NOT EXISTS(SELECT 1 FROM lab_testcase WHERE experiment_id=v_lab AND case_name='基础样例');
    INSERT INTO lab_testcase(experiment_id,case_name,input_data,expected_output,score,is_hidden,sort_order)
      SELECT v_lab,'隐藏边界样例','-4 9','5',50,TRUE,2
      WHERE NOT EXISTS(SELECT 1 FROM lab_testcase WHERE experiment_id=v_lab AND case_name='隐藏边界样例');
    INSERT INTO kg_experiment_knowledge(experiment_id,knowledge_id) VALUES(v_lab,v_k2) ON CONFLICT DO NOTHING;

    -- 教师收件箱演示：模拟学生交卷提醒，重复运行不会重复生成。
    SELECT notification_id INTO v_notice FROM sys_notification
      WHERE sender_id=v_student AND target_user_id=v_teacher AND biz_type='EXAM_SUBMITTED' AND biz_id=v_exam_past LIMIT 1;
    IF v_notice IS NULL THEN
      INSERT INTO sys_notification(sender_id,title,content,target_user_id,biz_type,biz_id,jump_url)
        VALUES(v_student,'收到考试交卷：演示考试（已结束）','演示学生已提交「演示考试（已结束）」。',v_teacher,'EXAM_SUBMITTED',v_exam_past,'/teacher/teacherb/workspace.html?tab=exams')
        RETURNING notification_id INTO v_notice;
      INSERT INTO sys_user_notification(notification_id,user_id) VALUES(v_notice,v_teacher) ON CONFLICT(notification_id,user_id) DO NOTHING;
    END IF;
END $$;

COMMIT;

-- 执行后检查：教师端使用 teacher001 登录；演示学生账号为 20240101（若初始化 SQL 已创建）。
-- SELECT course_name FROM edu_course WHERE course_code='DEMO-TEACHER-B';
-- SELECT name,start_time,end_time FROM exam_exam WHERE name LIKE '演示考试%';
