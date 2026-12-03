/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.service.qrcode;

import com.zekun.server.bean.MiniAppResponse;
import com.zekun.server.bean.qrcode.CreateQrCodeRequest;
import com.zekun.server.bean.qrcode.GenerateQrCodeRequest;
import com.zekun.server.bean.qrcode.QrCodeBean;
import com.zekun.server.bean.qrcode.QrCodeResponse;
import com.zekun.server.bean.qrcode.QueryQrCodeRequest;
import com.zekun.server.bean.qrcode.UpdateQrCodeRequest;
import com.zekun.server.enums.QrCodeType;

import java.io.OutputStream;

/**
 * 二维码管理Service
 *
 * @since 2024-01-11
 */
public interface QrCodeService {
    /**
     * Save qr code string.
     *
     * @param request the request
     * @return the string
     */
    String saveQrCode(CreateQrCodeRequest request);

    /**
     * Delete qr code.
     *
     * @param id the id
     */
    void deleteQrCode(String id);

    /**
     * Update qr code.
     *
     * @param request the request
     */
    void updateQrCode(UpdateQrCodeRequest request);

    /**
     * Query qr code mini app response.
     *
     * @param request the request
     * @return the mini app response
     */
    MiniAppResponse<QrCodeResponse> queryQrCodes(QueryQrCodeRequest request);

    /**
     * Generate qr code.
     *
     * @param request the request
     * @param qrCodeBean the qr code bean
     * @param output the output
     */
    void generateQrCode(GenerateQrCodeRequest request, QrCodeBean qrCodeBean, OutputStream output);

    /**
     * Check request params.
     *
     * @param request the request
     * @return qrCodeBean the qr code bean
     */
    QrCodeBean checkRequestParams(GenerateQrCodeRequest request);

    /**
     * Check version status match code type.
     *
     * @param versionStatus the version status
     * @param qrCodeType the qr code type
     */
    void checkVersionStatusMatchCodeType(String versionStatus, QrCodeType qrCodeType);

    /**
     * Check qr code match request type qr code bean.
     *
     * @param id the id
     * @param code the code
     * @return the qr code bean
     */
    QrCodeBean checkQrCodeMatchRequestType(String id, int code);
}
