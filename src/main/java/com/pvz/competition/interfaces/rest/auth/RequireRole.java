package com.pvz.competition.interfaces.rest.auth;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标注在 Controller 方法上，要求当前用户具有指定角色。
 * 支持多个角色（满足其一即可）。
 * ADMIN 始终通过所有角色检查。
 *
 * 用法: @RequireRole({"ORGANIZER"}) 或 @RequireRole({"ORGANIZER", "ADMIN"})
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireRole {
    String[] value();
}
