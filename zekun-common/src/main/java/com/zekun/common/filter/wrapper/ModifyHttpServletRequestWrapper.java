/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.filter.wrapper;

import java.util.Arrays;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;

/**
 * 修改头transId信息
 *
 * @since 2023-01-12
 */
public class ModifyHttpServletRequestWrapper extends HttpServletRequestWrapper {
    Map<String, String> headerMap = new HashMap<>();
    public ModifyHttpServletRequestWrapper(HttpServletRequest request) {
        super(request);
    }

    /**
     * 增加http header
     *
     * @param name 字段名
     * @param value 字段值
     */
    public void addHeader(String name, String value) {
        headerMap.put(name, value);
    }

    @Override
    public String getHeader(String name) {
        String value = super.getHeader(name);
        if (headerMap.containsKey(name)) {
            value = headerMap.get(name);
        }
        return value;
    }

    @Override
    public Enumeration<String> getHeaders(String name) {
        List<String> values = Collections.list(super.getHeaders(name));
        if (headerMap.containsKey(name)) {
            values = Arrays.asList(headerMap.get(name));
        }
        return Collections.enumeration(values);
    }

    @Override
    public Enumeration<String> getHeaderNames() {
        List<String> headerNames = Collections.list(super.getHeaderNames());
        for (String name : headerMap.keySet()) {
            headerNames.add(name);
        }
        return Collections.enumeration(headerNames);
    }
}
