/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.result;

import com.zekun.common.locale.MessageUtils;

/**
 * 构造返回结果信息
 *
 * @since 2022-02-12
 */
public class ZekunResultBuilder {
    /**
     * 成功，不包含具体数据
     *
     * @param type ZekunResultCode
     * @return ZekunResult<T>
     */
    public static <T> ZekunResult<T> successWithoutData(ZekunResultType type) {
        ZekunResult<T> result = new ZekunResult<T>();
        result.setType(type);
        result.setMessage(MessageUtils.message(type.getMsg()));
        return result;
    }

    /**
     * 成功，包含具体数据
     *
     * @param template T
     * @param type ZekunResultCode
     * @return ZekunResult
     */
    public static <T> ZekunResult<T> successWithData(T template, ZekunResultType type) {
        return new ZekunResult<T>(type, MessageUtils.message(type.getMsg()), template);
    }

    /**
     * 失败，返回失败信息
     *
     * @param type ZekunResultCode
     * @return ZekunResult
     */
    public static <T> ZekunResult<T> failed(ZekunResultType type) {
        ZekunResult<T> result = new ZekunResult<T>();
        result.setType(type);
        result.setMessage(MessageUtils.message(type.getMsg()));
        return result;
    }

    /**
     * 失败，返回原始失败信息
     *
     * @param type ZekunResultCode
     * @return ZekunResult
     */
    public static <T> ZekunResult<T> failedRaw(ZekunResultType type) {
        ZekunResult<T> result = new ZekunResult<T>();
        result.setType(type);
        result.setMessage(type.getMsg());
        return result;
    }

    /**
     * 失败，wsf返回失败信息
     *
     * @param type ZekunResultCode
     * @param errMsg String
     * @return ZekunResult
     */
    public static <T> ZekunResult<T> failed(ZekunResultType type, String errMsg) {
        ZekunResult<T> result = new ZekunResult<T>();
        result.setType(type);
        if (errMsg != null && errMsg.startsWith("ZEKUN.")) {
            result.setMessage(MessageUtils.message(errMsg));
        } else {
            result.setMessage(errMsg);
        }
        return result;
    }

    /**
     * 返回原始失败信息，过滤器一场场景，统一异常捕获
     *
     * @param type ZekunResultCode
     * @param errMsg String
     * @return ZekunResult
     */
    public static <T> ZekunResult<T> failedRaw(ZekunResultType type, String errMsg) {
        ZekunResult<T> result = new ZekunResult<T>();
        result.setType(type);
        result.setMessage(errMsg);
        return result;
    }
}
