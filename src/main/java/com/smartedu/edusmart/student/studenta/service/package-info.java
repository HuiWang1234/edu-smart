/**
 * 学生端 A（课程、作业、考试、AI 助教）服务层。
 *
 * <p>只依赖 {@code common} 层的实体、Mapper、常量与通用工具，以及本子包的 DTO；
 * 需要复杂 SQL 时在 {@code studenta} 下自建带 {@code @Mapper} 注解的 Mapper 接口。
 */
package com.smartedu.edusmart.student.studenta.service;
