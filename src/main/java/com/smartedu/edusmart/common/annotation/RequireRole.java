package com.smartedu.edusmart.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 接口级角色校验注解：配合 AuthInterceptor 使用。
 * 不标注时按接口路径前缀推断所需角色（/api/admin/** → ADMIN，依此类推）。
 * 标注时以注解值为准，value 为空表示仅需登录。
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireRole {

    /** 允许访问的角色编码，如 {"ADMIN", "TEACHER"}；空数组表示仅校验登录态 */
    String[] value() default {};
}
