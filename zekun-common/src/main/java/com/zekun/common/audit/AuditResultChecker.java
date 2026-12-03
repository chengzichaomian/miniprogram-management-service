/*
 * Copyright (c) Zekun 2024-2024. All rights reserved.
 */

package com.zekun.common.audit;

/**
 * 审计结果校验器：根据方法返回值判断本次调用属于成功还是失败。
 *
 * <p>默认实现把非空的返回值视为成功；业务侧可提供更精确的实现，
 * 例如按统一返回体中的 resultType 判定。
 *
 * @since 2024-01-20
 */
public interface AuditResultChecker {
    /**
     * 判断返回值代表的调用是否成功。
     *
     * @param returnObj 方法返回值
     * @return true 表示成功
     */
    default boolean isSuccess(Object returnObj) {
        return returnObj != null;
    }
}
