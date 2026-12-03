/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.rolecheck.aspect;

import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.exception.ZekunReturn;
import com.zekun.common.rolecheck.annotation.ApiPermission;
import com.zekun.common.rolecheck.annotation.RoleType;
import com.zekun.common.rolecheck.service.Validate;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

/**
 * 功能描述
 *
 * @since 2022-03-11
 */
@Aspect
@Component("roleCheck")
@Slf4j
public class RoleCheckAspect {
    private static final String POINT_CUT = "execution(* com.zekun.server..api..*(..))";

    /**
     * 角色检查
     *
     * @param joinPoint JoinPoint
     */
    @Before(RoleCheckAspect.POINT_CUT)
    public void roleCheck(JoinPoint joinPoint) {
        log.debug("Enter RoleCheckAspect.");
        if (joinPoint.getSignature() instanceof MethodSignature) {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            ApiPermission annotation = signature.getMethod().getAnnotation(ApiPermission.class);
            if (annotation == null) {
                log.error("annotation not config.");
                ZekunReturn.response(ZekunResultBuilder.failed(ZekunResultType.AUTH_FAILED, "ZEKUN.AUTH.FAILED"));
            }
            RoleType[] roles = annotation.value();
            if (roles == null || roles.length == 0) {
                log.error("annotation value not config.");
                ZekunReturn.response(ZekunResultBuilder.failed(ZekunResultType.AUTH_FAILED, "ZEKUN.AUTH.FAILED"));
            }
            for (int i = 0; i < roles.length; i++) {
                if (Validate.validateParam(roles[i].getStr())) {
                    return;
                }
            }
            log.error("Role Check failed.");
            ZekunReturn.response(ZekunResultBuilder.failed(ZekunResultType.AUTH_FAILED, "ZEKUN.AUTH.FAILED"));
        }
    }
}
