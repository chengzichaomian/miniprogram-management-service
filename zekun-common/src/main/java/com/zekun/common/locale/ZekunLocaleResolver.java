/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.locale;

import com.zekun.common.consts.ZekunConst;

import com.zekun.common.utils.ServletRequestUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.lang.Nullable;
import org.springframework.web.servlet.LocaleResolver;

import java.util.Locale;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import static com.zekun.common.consts.ZekunConst.LANG_IN_COOKIE;
import static com.zekun.common.consts.ZekunConst.LANG;
import static com.zekun.common.consts.ZekunConst.LANG_IN_SESSION;

/**
 * 线程语言处理
 *
 * @since 2022-02-26
 */
public class ZekunLocaleResolver implements LocaleResolver {
    @Override
    public Locale resolveLocale(HttpServletRequest request) {
        String lang = request.getHeader(LANG);
        if (StringUtils.isEmpty(lang)) {
            lang = ServletRequestUtil.getCookieByName(LANG_IN_COOKIE);
        }
        HttpSession session = request.getSession();
        Locale locale = Locale.getDefault();
        if (StringUtils.isEmpty(lang)) {
            Locale localeInSession = (Locale) session.getAttribute(LANG_IN_SESSION);
            if (localeInSession != null) {
                locale = localeInSession;
            }
        } else {
            String[] language = lang.split(ZekunConst.UNDERLINE);
            locale = new Locale(language[0], language[1]);
            session.setAttribute(LANG_IN_SESSION, locale);
        }
        return locale;
    }

    @Override
    public void setLocale(
            HttpServletRequest request, @Nullable HttpServletResponse response, @Nullable Locale locale) {}
}
