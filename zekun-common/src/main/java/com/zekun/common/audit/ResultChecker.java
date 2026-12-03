/*
 *  Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.audit;

import com.zekun.common.result.ZekunResult;
import com.zekun.common.result.ZekunResultType;

import org.springframework.stereotype.Component;

/**
 * 接口执行结果根据统一返回的 zekunResult 判断是否成功。
 *
 * <p>供 {@code @AuditLog(resultChecker = ResultChecker.class)} 使用。
 *
 * @since 2022-01-28
 */
@Component
public class ResultChecker implements AuditResultChecker {
    @Override
    public boolean isSuccess(Object returnObj) {
        if (returnObj == null) {
            return false;
        }
        // 默认为结果失败
        String resultCode = ZekunResultType.SYSTEM_FAULT.getCode();
        if (returnObj instanceof ZekunResult) {
            resultCode = ((ZekunResult) returnObj).getType().getCode();
        }
        return ZekunResultType.SUCCESS.getCode().equals(resultCode);
    }
}
