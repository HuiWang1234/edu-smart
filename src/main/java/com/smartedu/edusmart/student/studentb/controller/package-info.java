/**
 * 学生端 B（实验、知识图谱查看、个人中心、消息中心）控制器层。
 *
 * <p>分工约定：
 * <ul>
 *   <li>接口路径统一使用业务前缀，如 {@code /api/student/lab}、{@code /api/student/kg}、
 *       {@code /api/student/notice}、{@code /api/student/center}，不要带 {@code studentb} 人名段。</li>
 *   <li>鉴权统一调用 {@code SessionContext.requireStudent(session)}，只处理 STUDENT 角色。</li>
 *   <li>响应统一使用 {@code ApiResponse}，分页使用 {@code PageResult}，异常抛出 {@code BizException}。</li>
 *   <li>对应页面约定放在 {@code /student/studentb/} 下，由 {@code common/js/layout.js} 统一登记菜单与路由。</li>
 *   <li>{@code common} 包只 import 不修改；共用个人主页 {@code /student/home.html}、
 *       个人信息页 {@code /common/profile.html} 与根层 {@code StudentController} 由组长维护，本子包不改动。</li>
 * </ul>
 */
package com.smartedu.edusmart.student.studentb.controller;
