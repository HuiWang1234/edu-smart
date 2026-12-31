/**
 * 教师端 C（班级与学生管理、学生账号导入、站内通知/消息中心）控制器层。
 *
 * <p>对应任务书中核心成员负责的教师端部分。分工约定：
 * <ul>
 *   <li>接口路径统一使用业务前缀，如 {@code /api/teacher/class}、{@code /api/teacher/import}、
 *       {@code /api/teacher/notice}，不要带 {@code teacherc} 人名段。</li>
 *   <li>教师端页面鉴权调用 {@code SessionContext.requireTeacher(session)}；若同一接口需供管理员端复用，
 *       可改用 {@code SessionContext.requireRole(session, "ADMIN", "TEACHER")}。</li>
 *   <li>响应统一使用 {@code ApiResponse}，分页使用 {@code PageResult}，异常抛出 {@code BizException}。</li>
 *   <li>对应页面约定放在 {@code /teacher/teacherc/} 下，由 {@code common/js/layout.js} 统一登记菜单与路由。</li>
 *   <li>{@code common} 包只 import 不修改；共用个人主页 {@code /teacher/home.html} 与根层
 *       {@code TeacherController} 由组长维护，本子包不改动。</li>
 * </ul>
 */
package com.smartedu.edusmart.teacher.teacherc.controller;
