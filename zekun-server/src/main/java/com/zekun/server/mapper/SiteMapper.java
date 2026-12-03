/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.mapper;

import com.zekun.server.bean.site.SiteInfo;
import com.zekun.server.bean.site.SiteJoinInfo;
import com.zekun.server.enums.SiteStatus;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.Instant;

/**
 * 站点mapper
 *
 * @since 2023-08-15
 */
@Mapper
public interface SiteMapper {
    /**
     * 查询站点数量
     *
     * @param siteId 站点ID
     * @param tenantId 对应的租户ID
     * @return 站点数量
     */
    int getSiteCount(@Param("siteId") String siteId, @Param("tenantId") String tenantId);

    /**
     * 创建站点
     *
     * @param siteInfo 站点信息
     */
    void createSite(SiteInfo siteInfo);

    /**
     * 删除站点
     *
     * @param siteId 站点ID
     * @param tenantId 对应的租户ID
     */
    void deleteSite(@Param("siteId") String siteId, @Param("tenantId") String tenantId);

    /**
     * 查询站点加盟数量
     *
     * @param siteId 站点ID
     * @param tenantId 加盟的租户ID
     * @return 站点数量
     */
    int getSiteJoinCount(@Param("siteId") String siteId, @Param("tenantId") String tenantId);

    /**
     * 创建站点
     *
     * @param siteJoinInfo 站点加盟信息
     */
    void joinSite(SiteJoinInfo siteJoinInfo);

    /**
     * 解除站点加盟
     *
     * @param siteId 站点ID
     * @param tenantId 加盟的租户ID
     */
    void quitSite(@Param("siteId") String siteId, @Param("tenantId") String tenantId);

    /**
     * 查询站点加盟
     *
     * @param siteId 站点ID
     * @param tenantId 加盟的租户ID
     * @return 加盟站点信息
     */
    SiteJoinInfo getSiteJoin(@Param("siteId") String siteId, @Param("tenantId") String tenantId);

    /**
     * 更新站点加盟状态
     *
     * @param siteId 站点ID
     * @param tenantId 加盟的租户ID
     * @param status 修改后的状态
     * @param statusTime 状态修改的时间
     */
    void updateJoinStatus(@Param("siteId") String siteId, @Param("tenantId") String tenantId, @Param("status")
        SiteStatus status, @Param("statusTime") Instant statusTime);
}
