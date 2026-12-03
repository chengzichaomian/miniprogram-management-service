/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.filter.strategy;

import com.zekun.common.result.ZekunResult;
import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.ctx.ZekunContext;
import com.zekun.common.exception.ZekunException;
import com.zekun.common.exception.ZekunReturn;
import com.zekun.server.bean.account.Account;
import com.zekun.server.bean.site.SiteJoinInfo;
import com.zekun.server.enums.SiteStatus;
import com.zekun.server.mapper.SiteMapper;
import com.zekun.server.service.AccountService;
import com.zekun.server.service.jwt.JwtService;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Arrays;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import static com.zekun.common.consts.ZekunConst.SITE_ID;
import static com.zekun.server.constants.RestConstants.APP_MANAGE_PATH;
import static com.zekun.server.constants.RestConstants.DELETE_ACCOUNT;
import static com.zekun.server.constants.RestConstants.IDE_MINIAPP_PATH;
import static com.zekun.server.constants.RestConstants.INNER_ACCOUNT_PATH;
import static com.zekun.server.constants.RestConstants.INNER_CONFIG_MANAGEMENT_PATH;
import static com.zekun.server.constants.RestConstants.OPEN_DEVICE_MANAGER_PATH;
import static com.zekun.server.constants.RestConstants.OPEN_HOST_APP_PATH;
import static com.zekun.server.constants.RestConstants.OPEN_MINIAPP_PATH;
import static com.zekun.server.constants.RestConstants.QUERY_APPROVED_COUNT;
import static com.zekun.server.constants.RestConstants.QUERY_ASSOCIATED_HOSTS;
import static com.zekun.server.constants.RestConstants.OPEN_ACCOUNT_PATH;
import static com.zekun.server.constants.RestConstants.OPEN_SITE_PATH;
import static com.zekun.server.constants.RestConstants.VERSION_MANAGE_PATH;

/**
 * JWT认证策略：解析Authorization中的JWT，同步租户账号，并建立请求上下文。
 *
 * @since 2022-05-25
 */
@Slf4j
@Service("jwtAuthStrategy")
public class JwtAuthStrategy implements ZekunRestFilter {
    /**
     * 平台接入场景下的账号类型，统一按管理员对待。
     */
    private static final String ACCOUNT_TYPE_ADMIN = "ADMIN";

    @Autowired
    private AccountService accountService;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private SiteMapper siteMapper;

    private final List<String> NO_CREATE_URLS = Arrays.asList(OPEN_ACCOUNT_PATH + DELETE_ACCOUNT, APP_MANAGE_PATH, VERSION_MANAGE_PATH);

    private static final List<String> NO_SITE_VALIDATE_URLS = Arrays.asList(OPEN_SITE_PATH, APP_MANAGE_PATH,
            IDE_MINIAPP_PATH, INNER_CONFIG_MANAGEMENT_PATH, OPEN_HOST_APP_PATH + QUERY_ASSOCIATED_HOSTS.substring(1),
            INNER_ACCOUNT_PATH, OPEN_MINIAPP_PATH + QUERY_APPROVED_COUNT, OPEN_ACCOUNT_PATH, VERSION_MANAGE_PATH,
            OPEN_DEVICE_MANAGER_PATH);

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
        Account account = new Account();
        if (interfaceInList(request.getRequestURI())) {
            account.setTenantId(claims.get("tenantID", String.class));
            account.setUserId(claims.get("userID", String.class));
            account.setTenantName(claims.get("tenantName", String.class));
            account.setUserName(claims.get("username", String.class));
        } else {
            // step2.创建/更新用户信息
            ZekunResult zekunResult = accountService.syncAccountFromClaims(claims);
            if (zekunResult.getType() != ZekunResultType.SUCCESS) {
                log.error("Failed to process the user.");
                ZekunReturn.response(ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.BUSINESS.FAILED"));
            }
            account = (Account) zekunResult.getData();
        }

        // step3.设置帐户信息到上下文，账号权限目前全设定为ADMIN
        ZekunContext.initContext(account.getTenantId(), account.getTenantName(), account.getUserId(),
                account.getUserName(), account.getAccountId(), ACCOUNT_TYPE_ADMIN);

        // step4. 校验登录用户是否有权操作指定站点
        String siteId = request.getHeader(SITE_ID);
        if (needValidateSite(request.getRequestURI())) {
            // 是否是登录租户管理的站点
            int siteCount = siteMapper.getSiteCount(siteId, account.getTenantId());
            // 是否是登录租户加盟的站点
            SiteJoinInfo siteJoinInfo = siteMapper.getSiteJoin(siteId, account.getTenantId());
            if (siteCount == 0 && siteJoinInfo == null) {
                ZekunReturn.response(
                        ZekunResultBuilder.failed(ZekunResultType.SITE_AUTH_FAILED, "ZEKUN.SITE_AUTH.FAILED"));
            }

            if (siteJoinInfo != null && !SiteStatus.ACTIVE.equals(siteJoinInfo.getStatus())) {
                ZekunReturn.response(ZekunResultBuilder.failed(ZekunResultType.FAIL, "ZEKUN.SITE_JOIN_DEPRECATED"));
            }
        }
        ZekunContext.setSiteId(siteId);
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

    private boolean interfaceInList(String uri) {
        for (String path : NO_CREATE_URLS) {
            if (uri.equals(path) || uri.startsWith(path)) {
                return true;
            }
        }
        return false;
    }

    private boolean needValidateSite(String uri) {
        for (String path : NO_SITE_VALIDATE_URLS) {
            if (uri.equals(path) || uri.startsWith(path)) {
                return false;
            }
        }
        return true;
    }
}
