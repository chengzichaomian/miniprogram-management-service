/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.utils;

import com.zekun.common.consts.ZekunConst;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Locale;

import static com.zekun.common.consts.ZekunConst.LANG;
import static com.zekun.common.consts.ZekunConst.LANG_IN_COOKIE;

/**
 * 请求工具类
 *
 * @since 2022-03-03
 */
@Slf4j
public class ServletRequestUtil {
    /**
     * ServletRequestUtil
     */
    public ServletRequestUtil() {}

    /**
     * getRequest
     *
     * @return HttpServletRequest
     */
    public static HttpServletRequest getRequest() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attrs != null ? attrs.getRequest() : null;
    }

    /**
     * getResponse
     *
     * @return HttpServletResponse
     */
    public static HttpServletResponse getResponse() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attrs != null ? attrs.getResponse() : null;
    }

    /**
     * setAttribute
     *
     * @param key String
     * @param value Object
     */
    public static void setAttribute(String key, Object value) {
        HttpServletRequest request = getRequest();
        if (request != null) {
            request.setAttribute(key, value);
        }
    }

    /**
     * getAttribute
     *
     * @param key String
     * @return Object
     */
    public static Object getAttribute(String key) {
        HttpServletRequest request = getRequest();
        return request != null ? request.getAttribute(key) : null;
    }

    /**
     * 获取当前请求的 URI。
     *
     * @return 请求 URI，无请求上下文时返回空串
     */
    public static String getRequestURI() {
        HttpServletRequest request = ServletRequestUtil.getRequest();
        if (request != null && request.getRequestURI() != null) {
            return request.getRequestURI();
        }
        return "";
    }

    /**
     * 根据名称获取cookie
     *
     * @param cookieName cookie名称
     * @return String
     */
    public static String getCookieByName(String cookieName) {
        String cookie = "";
        HttpServletRequest request = ServletRequestUtil.getRequest();
        if (request == null) {
            return cookie;
        }
        Cookie[] cookies = request.getCookies();
        if (cookies == null){
            return cookie;
        }
        for (Cookie c : cookies ){
            if (cookieName.equals(c.getName())) {
                cookie = c.getValue();
                break;
            }
        }
        return cookie;
    }

    /**
     * 设置语言信息到当前线程
     *
     * @param request HttpServletRequest
     */
    public static void setLocale(HttpServletRequest request) {
        setLocale(request, null);
    }

    /**
     * 设置语言信息到当前线程和响应对象（wsf框架使用响应对象的getLocale方法）
     *
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     */
    public static void setLocale(HttpServletRequest request, HttpServletResponse response) {
        String lang = request.getHeader(LANG);
        if (StringUtils.isEmpty(lang)) {
            lang = ServletRequestUtil.getCookieByName(LANG_IN_COOKIE);
        }
        if (!StringUtils.isEmpty(lang)) {
            String[] language = lang.split(ZekunConst.UNDERLINE);
            Locale locale = new Locale(language[0], language[1]);
            LocaleContextHolder.setLocale(locale, true);
            if (response != null) {
                response.setLocale(locale);
            }
        }
    }
}
