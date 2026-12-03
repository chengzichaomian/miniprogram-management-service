/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.ctx;

import lombok.Getter;

import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Magno application context, provides application configurations, init on app startup
 *
 * @since 2023-11-17
 */
public class ZekunConfigContext {
    /**
     * allowed login url
     */
    private static final String LOGIN_URL = "zekun.loginUrl";

    /**
     * 集成方标识（品牌方），默认 zekun
     */
    private static final String INTEGRATOR = "zekun.integrator";

    /**
     * 是否开启CSRF鉴权
     */
    private static final String CSRF_ENABLED = "zekun.csrf.enabled";

    /**
     * allowed audit max resource quantity
     */
    private static final String MAX_RESOURCE_QUANTITY = "zekun.audit.maxResourceQuantity";

    /**
     * allowed image max size
     */
    private static final String IMAGE_MAX_SIZE = "zekun.img.max_size";

    /**
     * allowed upload signature
     */
    private static final String UPLOAD_SIGNATURE = "zekun.upload.signature";

    /**
     * allowed framework period report time
     */
    private static final String PERIOD_REPORT_TIME = "zekun.periodReportTime";

    /**
     * allowed sdk max log time span
     */
    private static final String MAX_LOG_TIME_SPAN = "zekun.maxLogTimeSpan";

    /**
     * allowed operation and maintenance log reporting time interval
     */
    private static final String MAX_LOG_CACHE_COUNT = "zekun.maxLogCacheCount";

    /**
     * allowed device license
     */
    private static final String ENABLE_DEVICE_LICENSE = "zekun.device.enableDeviceLicense";

    /**
     * application context singleton
     */
    private static volatile ZekunConfigContext context;

    /**
     * all config item values
     * Notice: all values would convert to string format
     */
    @Getter
    private Map<String, Object> values = new HashMap<>();

    /**
     * make constructor private, use singleton mode
     */
    private ZekunConfigContext() {
    }

    /**
     * load given source values to application context
     *
     * @param source source config values
     */
    public void load(Map<String, Object> source) {
        if (MapUtils.isEmpty(source)) {
            return;
        }

        values.putAll(source);
    }

    /**
     * load given config item to application context
     *
     * @param key item key
     * @param value item value
     */
    public void load(String key, Object value) {
        if (StringUtils.isBlank(key) || value == null || (value instanceof String && "".equals(value))) {
            return;
        }

        values.put(key, value);
    }

    /**
     * 登录页链接
     *
     * @return String
     */
    public String getLoginUrl() {
        return getConfig(LOGIN_URL).orElse(null);
    }

    /**
     * 集成方名称
     *
     * @return String
     */
    public String getIntegrator() {
        return getConfig(INTEGRATOR).orElse("zekun");
    }

    /**
     * 是否开启CSRF鉴权
     *
     * @return boolean
     */
    public boolean isCsrfEnabled() {
        return getConfig(CSRF_ENABLED).map(Boolean::parseBoolean).orElse(true);
    }

    /**
     * 审核资源最大数量
     *
     * @return int
     */
    public int getMaxResourceQuantity() {
        Optional<String> optional = getConfig(MAX_RESOURCE_QUANTITY);
        return optional.map(Integer::valueOf).orElse(10);
    }

    /**
     * 上传图片单张大小最大值
     *
     * @return int
     */
    public int getImageMaxSize() {
        Optional<String> optional = getConfig(IMAGE_MAX_SIZE);
        return optional.map(Integer::valueOf).orElse(1048576);
    }

    /**
     * 小程序包签名开关
     *
     * @return boolean
     */
    public boolean getUploadSignature() {
        Optional<String> optional = getConfig(UPLOAD_SIGNATURE);
        return optional.map(Boolean::valueOf).orElse(true);
    }

    /**
     * 运行时framework框架错误日志周期性上报时间
     *
     * @return 分钟
     */
    public int getPeriodReportTime() {
        Optional<String> optional = getConfig(PERIOD_REPORT_TIME);
        return optional.map(Integer::valueOf).orElse(5);
    }

    /**
     * sdk侧最大日志缓存日志时间
     *
     * @return 毫秒
     */
    public int getMaxLogTimeSpan() {
        Optional<String> optional = getConfig(MAX_LOG_TIME_SPAN);
        return optional.map(Integer::valueOf).orElse(3600000);
    }

    /**
     * 上报日志条数
     *
     * @return 条数
     */
    public int getMaxLogCacheCount() {
        Optional<String> optional = getConfig(MAX_LOG_CACHE_COUNT);
        return optional.map(Integer::valueOf).orElse(10);
    }

    /**
     * 设备数量限制开关
     *
     * @return 条数
     */
    public boolean getEnableDeviceLicense() {
        Optional<String> optional = getConfig(ENABLE_DEVICE_LICENSE);
        return optional.map(Boolean::valueOf).orElse(true);
    }

    /**
     * get config value by key
     *
     * @param key config item key
     * @return config item value
     */
    public Optional<String> getConfig(String key) {
        if (StringUtils.isBlank(key) || getValues() == null || getValues().isEmpty()) {
            return Optional.empty();
        }

        // format key to lower case
        String lowerCaseKey = key.toLowerCase(Locale.ENGLISH);

        if (!getValues().containsKey(key) && !getValues().containsKey(lowerCaseKey)) {
            return Optional.empty();
        }
        // 对接etcd时，所有配置改为小写，所以先取小写，再取大写，zekun.audit.maxresourcequantity
        Object value = getValues().get(lowerCaseKey);
        if (value == null) {
            value = getValues().get(key);
        }
        if (value == null) {
            return Optional.empty();
        }

        return Optional.ofNullable(value.toString());
    }

    /**
     * return current application context, if not exist, construct new
     *
     * @return application context
     */
    public static ZekunConfigContext get() {
        if (context == null) {
            synchronized (ZekunConfigContext.class) {
                if (context == null) {
                    context = new ZekunConfigContext();
                }
            }
        }
        return context;
    }
}
