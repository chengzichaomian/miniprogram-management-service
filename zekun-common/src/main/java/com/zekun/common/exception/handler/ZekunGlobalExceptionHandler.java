/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.exception.handler;

import com.zekun.common.result.ZekunResult;
import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.exception.ZekunException;
import com.zekun.common.exception.ZekunRuntimeException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 功能描述
 *
 * @since 2022-03-12
 */
@ControllerAdvice
public class ZekunGlobalExceptionHandler {
    /**
     * 处理自定义的业务异常
     *
     * @param ex ZekunRuntimeException
     * @return ZekunResult
     */
    @ExceptionHandler(ZekunRuntimeException.class)
    @ResponseBody
    public ZekunResult allExceptionHandler(ZekunRuntimeException ex) {
        return ex.getResult();
    }

    /**
     * 处理其他异常
     *
     * @param ex ZekunException
     * @return ZekunResult
     */
    @ExceptionHandler(value = ZekunException.class)
    @ResponseBody
    public ZekunResult exceptionHandler(ZekunException ex) {
        return ZekunResultBuilder.failed(ZekunResultType.FAIL, ex.getMessage());
    }
}
