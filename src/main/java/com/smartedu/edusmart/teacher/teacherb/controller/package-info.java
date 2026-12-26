/**
 * 教师端 B（考试管理、实验管理、知识图谱编辑）控制器层。
 *
 * <p>分工约定：
 * <ul>
 *   <li>接口路径统一使用业务前缀，如 {@code /api/teacher/exam}、{@code /api/teacher/lab}、
 *       {@code /api/teacher/kg}，不要带 {@code teacherb} 人名段。</li>
 *   <li>鉴权统一调用 {@code SessionContext.requireTeacher(session)}，只处理 TEACHER 角色。</li>
 *   <li>响应统一使用 {@code ApiResponse}，分页使用 {@code PageResult}，异常抛出 {@code BizException}。</li>
 *   <li>对应页面约定放在 {@code /teacher/teacherb/} 下，由 {@code common/js/layout.js} 统一登记菜单与路由。</li>
 *   <li>{@code common} 包只 import 不修改；共用个人主页 {@code /teacher/home.html} 与根层
 *       {@code TeacherController} 由组长维护，本子包不改动。</li>
 * </ul>
 */
package com.smartedu.edusmart.teacher.teacherb.controller;
