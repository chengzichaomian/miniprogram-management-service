/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.service;

import javax.servlet.http.HttpServletRequest;

import com.zekun.common.result.ZekunResult;
import com.zekun.server.bean.MiniAppResponse;
import com.zekun.server.bean.hostapp.AssociateHostAppRequest;
import com.zekun.server.bean.hostapp.DeleteHostAppRequest;
import com.zekun.server.bean.hostapp.HostAppInfo;
import com.zekun.server.bean.hostapp.QueryHostAppRequest;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 宿主应用对应的管理Service
 *
 * @since 2023-06-08
 */
public interface HostAppManagementService {
    /**
     * Create host app.
     *
     * @param request the create host app request
     * @return the zekun result
     */
    ZekunResult createHostApp(HttpServletRequest request);

    /**
     * Update host app.
     *
     * @param request the update host app request
     * @return the zekun result
     */
    ZekunResult updateHostApp(HttpServletRequest request);

    /**
     * Get host by name.
     *
     * @param request the request
     * @return the zekun result
     */
    ZekunResult<MiniAppResponse<HostAppInfo>> getHostAppByName(QueryHostAppRequest request);

    /**
     * Query host list.
     *
     * @param request the request
     * @return the zekun result
     */
    ZekunResult<MiniAppResponse<HostAppInfo>> getHostAppList(QueryHostAppRequest request);

    /**
     * Associate tenant with host apps.
     *
     * @param associateHostAppRequest associateHostAppRequest
     * @return the zekun result
     */
    ZekunResult associateHosts(@RequestBody AssociateHostAppRequest associateHostAppRequest);

    /**
     * Dissociate tenant with host apps.
     *
     * @param associateHostAppRequest associateHostAppRequest
     * @return the zekun result
     */
    ZekunResult dissociateHosts(@RequestBody AssociateHostAppRequest associateHostAppRequest);

    /**
     * Get host apps associated with current tenant.
     *
     * @param request request
     * @return the zekun result
     */
    ZekunResult<MiniAppResponse<HostAppInfo>> queryAssociatedHosts(QueryHostAppRequest request);

    /**
     * delete host app by id.
     *
     * @param request the delete host app request
     */
    void deleteHostAppById(DeleteHostAppRequest request);
}
