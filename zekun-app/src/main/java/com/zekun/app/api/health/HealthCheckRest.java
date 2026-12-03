/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.app.api.health;

import com.zekun.app.constants.WebRestConstants;
import com.zekun.common.result.ZekunResult;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.audit.NoAuditLog;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 健康检查接口
 *
 * @since 2022-09-08
 */
@RestController
public class HealthCheckRest {
    /**
     * 健康检查接口
     *
     * @return 账号信息
     */
    @NoAuditLog(reason = "health check.")
    @GetMapping(value = WebRestConstants.HEALTH_CHECK)
    public ZekunResult healthCheck() {
        return new ZekunResult(ZekunResultType.SUCCESS, "The service is normal.", null);
    }
}
