/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.mapper;

import com.zekun.server.bean.qrcode.QrCodeBean;
import com.zekun.server.bean.qrcode.QrCodeQuery;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 二维码管理Mapper
 *
 * @since 2024-01-12
 */
@Mapper
public interface QrCodeMapper {
    /**
     * Insert qr code.
     *
     * @param qrCodeBean the qr code bean
     */
    void insertQrCode(@Param("qrCodeBean") QrCodeBean qrCodeBean);

    /**
     * Delete qr code by id.
     *
     * @param id the id
     */
    void deleteQrCodeById(@Param("id") String id);

    /**
     * Query qr code by params list.
     *
     * @param qrCodeQuery the qr code query
     * @return the list
     */
    List<QrCodeBean> queryQrCodeByParams(@Param("qrCodeQuery") QrCodeQuery qrCodeQuery);

    /**
     * Query qr code by mapp id and label.
     *
     * @param mappId the mapp id
     * @param label the label
     * @return the list
     */
    List<QrCodeBean> queryQrCodeByMappIdAndLabel(@Param("mappId") String mappId, @Param("label") String label);

    /**
     * Query qr code by id qr code bean.
     *
     * @param id the id
     * @return the qr code bean
     */
    QrCodeBean queryQrCodeById(@Param("id") String id);

    /**
     * Update qr code.
     *
     * @param qrCodeBean the qr code bean
     */
    void updateQrCode(@Param("qrCodeBean") QrCodeBean qrCodeBean);

    /**
     * Delete qr code by mapp id.
     *
     * @param mappId the mapp id
     */
    void deleteQrCodeByMappId(@Param("mappId") String mappId);
}
