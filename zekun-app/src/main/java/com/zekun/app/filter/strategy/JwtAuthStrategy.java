/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.filter.strategy;

import java.nio.charset.StandardCharsets;
import java.security.Key;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.zekun.app.bean.user.UserInfo;
import com.zekun.app.service.jwt.JwtService;
import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.ctx.ZekunContext;
import com.zekun.common.exception.ZekunException;
import com.zekun.common.exception.ZekunReturn;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;

/**
 * JWT认证策略：解析Authorization中的JWT并建立请求上下文。
 *
 * @since 2022-05-25
 */
@Slf4j
@Service("jwtAuthStrategy")
public class JwtAuthStrategy implements ZekunRestFilter {
    @Autowired
    private JwtService jwtService;

    /**
     * 过滤器实现
     *
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     */
    @Override
    public void filter(HttpServletRequest request, HttpServletResponse response) {
        log.debug("Handle JWT authentication.");
        // step1.解析jwt
        Claims claims = null;
        try {
            claims = parseJwt(request);
        } catch (ZekunException e) {
            log.error("Parse jwt exception.");
            ZekunReturn.response(ZekunResultBuilder.failed(ZekunResultType.AUTH_FAILED, "ZEKUN.AUTH.FAILED"));
        }
        if (claims == null) {
            log.error("Parse jwt error.");
            ZekunReturn.response(ZekunResultBuilder.failed(ZekunResultType.AUTH_FAILED, "ZEKUN.AUTH.FAILED"));
        }
        UserInfo userInfo = new UserInfo();
        userInfo.setTenantId(claims.get("tenantID", String.class));
        userInfo.setUserId(claims.get("userID", String.class));
        userInfo.setTenantName(claims.get("tenantName", String.class));
        userInfo.setUserName(claims.get("username", String.class));
        // step3.设置帐户信息到上下文
        ZekunContext.initContext(userInfo.getTenantId(), userInfo.getTenantName(), userInfo.getUserId(),
                userInfo.getUserName(), userInfo.getAccountId(), userInfo.getAccountType());
    }

    private Claims parseJwt(HttpServletRequest request) throws ZekunException {
        Claims claims = null;
        final String jwt = request.getHeader("Authorization");
        if (StringUtils.isEmpty(jwt) || !jwt.startsWith("Bearer")) {
            log.error("Missing or invalid Authorization header.");
            return claims;
        }
        // 去除Bearer后的部分
        final String token = jwt.substring(7);

        String secret = jwtService.fetchJwtKey();
        claims = signatureVerification(secret, token);
        return claims;
    }

    private Claims signatureVerification(String secret, String token) {
        Claims claims = null;
        if (StringUtils.isEmpty(secret)) {
            log.error("get secret failed.");
            return claims;
        }
        byte[] jwtSecretBytes = secret.getBytes(StandardCharsets.ISO_8859_1);
        Key key = Keys.hmacShaKeyFor(jwtSecretBytes);
        try {
            claims = Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody();
        } catch (Exception e) {
            log.error("Signature verification failed.");
        }
        return claims;
    }
}
