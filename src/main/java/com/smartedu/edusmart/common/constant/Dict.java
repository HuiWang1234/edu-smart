package com.smartedu.edusmart.common.constant;

/**
 * 数据库 ENUM 取值常量（与 eduhub_init.sql 中 enum_* 类型一一对应）
 * 实体字段统一用 String 接收，写入时由 Mapper 加 ::enum_* 强转
 */
public final class Dict {

    private Dict() {
    }

    /** enum_role_code */
    public static final class RoleCode {
        public static final String ADMIN = "ADMIN";
        public static final String TEACHER = "TEACHER";
        public static final String STUDENT = "STUDENT";
    }

    /** enum_gender */
    public static final class Gender {
        public static final String M = "M";
        public static final String F = "F";
        public static final String OTHER = "OTHER";
    }

    /** enum_user_status */
    public static final class UserStatus {
        public static final String ACTIVE = "ACTIVE";
        public static final String DISABLED = "DISABLED";
    }

    /** enum_audit_status */
    public static final class AuditStatus {
        public static final String PENDING = "PENDING";
        public static final String APPROVED = "APPROVED";
        public static final String REJECTED = "REJECTED";
    }

    /** enum_login_result */
    public static final class LoginResult {
        public static final String SUCCESS = "SUCCESS";
        public static final String FAIL = "FAIL";
    }

    /** enum_target_role */
    public static final class TargetRole {
        public static final String ADMIN = "ADMIN";
        public static final String TEACHER = "TEACHER";
        public static final String STUDENT = "STUDENT";
        public static final String ALL = "ALL";
    }

    /** enum_course_status */
    public static final class CourseStatus {
        public static final String DRAFT = "DRAFT";
        public static final String PUBLISHED = "PUBLISHED";
        public static final String CLOSED = "CLOSED";
    }

    /** enum_import_result */
    public static final class ImportResult {
        public static final String SUCCESS = "SUCCESS";
        public static final String FAIL = "FAIL";
    }

    /** enum_hw_submission_status */
    public static final class HwSubmissionStatus {
        public static final String SUBMITTED = "SUBMITTED";
        public static final String GRADED = "GRADED";
    }

    /** enum_question_type_code */
    public static final class QuestionTypeCode {
        public static final String SINGLE_CHOICE = "SINGLE_CHOICE";
        public static final String MULTIPLE_CHOICE = "MULTIPLE_CHOICE";
        public static final String TRUE_FALSE = "TRUE_FALSE";
        public static final String FILL_BLANK = "FILL_BLANK";
        public static final String SHORT_ANSWER = "SHORT_ANSWER";
        public static final String PROGRAMMING = "PROGRAMMING";
    }

    /** enum_difficulty */
    public static final class Difficulty {
        public static final String EASY = "EASY";
        public static final String MEDIUM = "MEDIUM";
        public static final String HARD = "HARD";
    }

    /** enum_language */
    public static final class Language {
        public static final String C = "C";
        public static final String CPP = "CPP";
        public static final String JAVA = "JAVA";
        public static final String PYTHON = "PYTHON";
    }

    /** enum_relation_type */
    public static final class RelationType {
        public static final String PREREQUISITE = "PREREQUISITE";
        public static final String RELATED = "RELATED";
        public static final String PART_OF = "PART_OF";
    }

    /** enum_exam_submission_status */
    public static final class ExamSubmissionStatus {
        public static final String IN_PROGRESS = "IN_PROGRESS";
        public static final String SUBMITTED = "SUBMITTED";
        public static final String GRADED = "GRADED";
    }

    /** enum_ai_source_type */
    public static final class AiSourceType {
        public static final String MANUAL = "MANUAL";
        public static final String HOMEWORK_QUESTION = "HOMEWORK_QUESTION";
        public static final String EXAM_QUESTION = "EXAM_QUESTION";
    }

    /** enum_ai_message_role */
    public static final class AiMessageRole {
        public static final String SYSTEM = "SYSTEM";
        public static final String USER = "USER";
        public static final String ASSISTANT = "ASSISTANT";
    }

    /** enum_lab_submission_status */
    public static final class LabSubmissionStatus {
        public static final String PENDING = "PENDING";
        public static final String JUDGING = "JUDGING";
        public static final String ACCEPTED = "ACCEPTED";
        public static final String WRONG_ANSWER = "WRONG_ANSWER";
        public static final String COMPILE_ERROR = "COMPILE_ERROR";
        public static final String RUNTIME_ERROR = "RUNTIME_ERROR";
        public static final String TIME_LIMIT_EXCEEDED = "TIME_LIMIT_EXCEEDED";
        public static final String MEMORY_LIMIT_EXCEEDED = "MEMORY_LIMIT_EXCEEDED";
    }

    /**
     * 站内业务通知类型（sys_notification.biz_type，文本取值）
     * 由教师端 A/B/C 在业务动作发生时写入，学生端消息中心按此分类展示与筛选。
     */
    public static final class NotificationBizType {
        /** 作业发布提醒 */
        public static final String HOMEWORK_PUBLISH = "HOMEWORK_PUBLISH";
        /** 作业截止提醒 */
        public static final String HOMEWORK_DUE = "HOMEWORK_DUE";
        /** 考试开始提醒 */
        public static final String EXAM_START = "EXAM_START";
        /** 批改完成提醒（作业/考试） */
        public static final String GRADE_DONE = "GRADE_DONE";
        /** 实验评测完成提醒 */
        public static final String LAB_JUDGE_DONE = "LAB_JUDGE_DONE";
    }
}
