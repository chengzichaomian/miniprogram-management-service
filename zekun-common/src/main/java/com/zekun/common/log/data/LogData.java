/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.log.data;

import com.zekun.common.log.collector.LogCollector;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import org.slf4j.helpers.MessageFormatter;

import java.util.Date;
import java.util.HashMap;

/**
 * 日志记录的数据类型
 *
 * @since 2023-01-09
 */
@Getter
@Setter
@Slf4j
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LogData {
    private LogData() {

    }

    /**
     * 线程LogData对象
     */
    private static final ThreadLocal<LogData> LOG_DATA = new ThreadLocal<>();

    private static final ThreadLocal<HashMap<String, String>> PARAMS = new ThreadLocal<>();

    private static final ThreadLocal<StringBuilder> CONTENT_BUILDER = new ThreadLocal<>();

    /**
     * 线程Id
     */
    private long threadId = Thread.currentThread().getId();

    private String srcTransId;

    /**
     * 请求地址
     */
    private String reqUrl;

    /**
     * http请求方法 POST/GET
     */
    private String httpMethod;

    /**
     * 操作方法
     */
    private String method;

    /**
     * 操作标签
     */
    private String operatorTag;

    /**
     * 操作日期(调用日期)
     */
    @JsonIgnore
    private Date logDate;

    /**
     * 业务处理耗时
     */
    private long costTime;

    private String content;

    private HashMap<String, String> extraParams;

    /**
     * 执行状态 成功(true)/异常(false)  默认失败false
     */
    private boolean isSuccess = false;

    @JsonIgnore
    private String loggerName = "Zekun";

    @JsonIgnore
    private Class<? extends LogCollector> collector;

    /**
     * 获取当前线程中的操作日志对象
     *
     * @return Gets the LogData in the current thread
     */
    public static LogData getCurrent() {
        if (LOG_DATA.get() == null) {
            LogData logData = new LogData();
            logData.setLogDate(new Date());
            HashMap<String, String> hashMap = PARAMS.get();
            if (hashMap == null) {
                PARAMS.set(new HashMap<>());
            }

            StringBuilder sb = CONTENT_BUILDER.get();
            if (sb == null) {
                CONTENT_BUILDER.set(new StringBuilder());
            }
            LOG_DATA.set(logData);
        }
        return LOG_DATA.get();
    }

    /**
     * 移除当前线程的logdata
     */
    public static void removeCurrent() {
        PARAMS.remove();
        CONTENT_BUILDER.remove();
        LOG_DATA.remove();
    }

    /**
     * 设置当前线程中的操作日志对象
     *
     * @param logData AopLog日志对象
     */
    public static void setCurrent(LogData logData) {
        if (CONTENT_BUILDER.get() != null) {
            logData.setContent(CONTENT_BUILDER.get().toString());
        }

        if (PARAMS.get() != null) {
            logData.setExtraParams(PARAMS.get());
        }
        LOG_DATA.set(logData);
    }

    public Date getLogDate() {
        return logDate == null ? null : (Date) logDate.clone();
    }

    public void setLogDate(Date logDate) {
        this.logDate = logDate == null ? null : (Date) logDate.clone();
    }

    /**
     * 增加记录参数
     *
     * @param key 字段名
     * @param value 字段值
     */
    public static void putParams(String key, String value) {
        HashMap<String, String> stringStringHashMap = PARAMS.get();
        if (stringStringHashMap == null) {
            stringStringHashMap = new HashMap<>();
            PARAMS.set(stringStringHashMap);
        }

        stringStringHashMap.put(key, value);
    }

    /**
     * 内容记录记录
     *
     * @param step 这里可以使用 该方法记录每一个步骤
     */
    public static void step(String step) {
        StringBuilder sb = CONTENT_BUILDER.get();
        if (sb != null) {
            sb.append(step).append(System.lineSeparator());
            CONTENT_BUILDER.set(sb);
        }
    }

    /**
     * 带动态参数的过程日志记录方法
     *
     * @param stepTemplate 日志模板
     * @param args 动态参数
     */
    public static void step(String stepTemplate, Object... args) {
        step(MessageFormatter.format(stepTemplate, args).getMessage());
    }

    /**
     * 日志记录操作类型
     */
    public interface OperateType {
        /**
         * 添加操作
         */
        String ADD = "ADD";

        /**
         * 修改操作
         */
        String MODIFY = "MODIFY";

        /**
         * 删除操作
         */
        String DELETE = "DELETE";

        /**
         * 查询操作
         */
        String QUERY = "QUERY";
    }
}
