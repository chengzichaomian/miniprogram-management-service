/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.result;

/**
 * 结果类型枚举
 *
 * @since 2022-02-11
 */
public enum ZekunResultType {
    /**
     * Success result type
     */
    SUCCESS("0", "ZEKUN.SUCCESS"),
    /**
     * Fail result type
     */
    FAIL("-1", "ZEKUN.FAIL"),
    /**
     * Not ready result type
     */
    NOT_READY("1", "ZEKUN.SERVER.NOT.READY"),
    /**
     * Auth failed result type
     */
    AUTH_FAILED("401", "ZEKUN.AUTH.FAILED"),

    /**
     * Site Auth failed result type
     */
    SITE_AUTH_FAILED("401", "ZEKUN.SITE_AUTH.FAILED"),

    /**
     * Flow control result type
     */
    FLOW_CONTROL("3", "ZEKUN.FLOW.CONTROL"),
    /**
     * Param invalid result type
     */
    PARAM_INVALID("4", "ZEKUN.PARAMETER.INVALID"),
    /**
     * Business failed result type
     */
    BUSINESS_FAILED("5", "ZEKUN.BUSINESS.FAILED"),
    /**
     * Not found result type
     */
    NOT_FOUND("7", "ZEKUN.NOT.FOUND"),
    /**
     * Developer need refine result type
     */
    DEVELOPER_NEED_REFINE("8", "ZEKUN.DEV.REFINE"),
    /**
     * System fault result type
     */
    SYSTEM_FAULT("9", "ZEKUN.SYSTEM.ERROR"),

    /**
     * Device control
     */
    DEVICE_CONTROL("10", "ZEKUN.DEVICE.CONTROL"),

    /**
     * Invalid access result type
     */
    INVALID_ACCESS("a", "ZEKUN.INVALID.ACCESS");

    String code;

    String msg;

    ZekunResultType(String code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public String getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
