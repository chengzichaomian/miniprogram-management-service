/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean;

import lombok.Data;

/**
 * 小程序配置信息
 *
 * @since 2022-11-22
 */
@Data
public class MiniAppConfigInfo {
    /**
     * 图片大小
     */
    private long pictureSize;

    /**
     * 审核资源张数
     */
    private int maxResourceQuantity;

    /**
     * 小程序签名开关
     */
    private boolean signature;

    /**
     * 周期性上报时间(单位为分钟)
     */
    private int periodReportTime;

    /**
     * 日志上传最长时间(单位为毫秒)
     */
    private long maxLogTimeSpan;

    /**
     * 上报日志条数
     */
    private int maxLogCacheCount;
}
