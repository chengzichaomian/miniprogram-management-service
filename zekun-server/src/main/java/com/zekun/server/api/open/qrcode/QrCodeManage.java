/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.api.open.qrcode;

import com.zekun.common.result.ZekunResult;
import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.log.data.LogData;
import com.zekun.common.rolecheck.annotation.ApiPermission;
import com.zekun.common.rolecheck.annotation.RoleType;
import com.zekun.common.audit.ResultChecker;
import com.zekun.common.utils.PrintStackTrace;
import com.zekun.server.bean.MiniAppResponse;
import com.zekun.server.bean.qrcode.CreateQrCodeRequest;
import com.zekun.server.bean.qrcode.DeleteQrCodeRequest;
import com.zekun.server.bean.qrcode.GenerateQrCodeRequest;
import com.zekun.server.bean.qrcode.QrCodeBean;
import com.zekun.server.bean.qrcode.QrCodeResponse;
import com.zekun.server.bean.qrcode.QueryQrCodeRequest;
import com.zekun.server.bean.qrcode.UpdateQrCodeRequest;
import com.zekun.server.constants.RestConstants;
import com.zekun.server.service.qrcode.QrCodeService;
import com.zekun.common.audit.AuditLog;

import com.alibaba.fastjson.util.IOUtils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.io.OutputStream;

import javax.servlet.http.HttpServletResponse;

/**
 * 二维码管理接口
 *
 * @since 2024-01-11
 */
@RestController
@RequestMapping(value = RestConstants.QR_CODE_PATH)
public class QrCodeManage {
    private static final String CONTENT_TYPE_IMAGE = "image/jpeg;charset=GB2312";

    @Autowired
    private QrCodeService qrCodeService;

    /**
     * Save qr code zekun result.
     *
     * @param request the request
     * @return the zekun result
     */
    @AuditLog(moduleName = RestConstants.QR_CODE_MODULE,
        objectType = RestConstants.QR_CODE_PATH + RestConstants.CREATE,
        operationName = LogData.OperateType.ADD, resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.CREATE)
    @ApiPermission({RoleType.DEVELOPER, RoleType.ADMIN})
    public ZekunResult<String> saveQrCode(@RequestBody CreateQrCodeRequest request) {
        String id = qrCodeService.saveQrCode(request);
        return ZekunResultBuilder.successWithData(id, ZekunResultType.SUCCESS);
    }

    /**
     * Delete qr code zekun result.
     *
     * @param request the request
     * @return the zekun result
     */
    @AuditLog(moduleName = RestConstants.QR_CODE_MODULE,
        objectType = RestConstants.QR_CODE_PATH + RestConstants.DELETE,
        operationName = LogData.OperateType.DELETE, resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.DELETE)
    @ApiPermission({RoleType.DEVELOPER, RoleType.ADMIN})
    public ZekunResult deleteQrCode(@RequestBody DeleteQrCodeRequest request) {
        qrCodeService.deleteQrCode(request.getId());
        return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
    }

    /**
     * Update qr code zekun result.
     *
     * @param request the request
     * @return the zekun result
     */
    @AuditLog(moduleName = RestConstants.QR_CODE_MODULE,
        objectType = RestConstants.QR_CODE_PATH + RestConstants.UPDATE,
        operationName = LogData.OperateType.MODIFY, resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.UPDATE)
    @ApiPermission({RoleType.DEVELOPER, RoleType.ADMIN})
    public ZekunResult updateQrCode(@RequestBody UpdateQrCodeRequest request) {
        qrCodeService.updateQrCode(request);
        return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
    }

    /**
     * Query qr code zekun result.
     *
     * @param request the request
     * @return the zekun result
     */
    @AuditLog(moduleName = RestConstants.QR_CODE_MODULE,
        objectType = RestConstants.QR_CODE_PATH + RestConstants.QUERY,
        operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.QUERY)
    @ApiPermission({RoleType.DEVELOPER, RoleType.ADMIN})
    public ZekunResult<MiniAppResponse<QrCodeResponse>> queryQrCodes(@RequestBody QueryQrCodeRequest request) {
        MiniAppResponse<QrCodeResponse> data = qrCodeService.queryQrCodes(request);
        return ZekunResultBuilder.successWithData(data, ZekunResultType.SUCCESS);
    }

    /**
     * Generate qr code zekun result.
     *
     * @param request the request
     * @param response the response
     * @return the zekun result
     */
    @AuditLog(moduleName = RestConstants.QR_CODE_MODULE,
        objectType = RestConstants.QR_CODE_PATH + RestConstants.CREATE_QR_CODE,
        operationName = LogData.OperateType.QUERY, resultChecker = ResultChecker.class)
    @PostMapping(value = RestConstants.CREATE_QR_CODE)
    @ApiPermission({RoleType.DEVELOPER, RoleType.ADMIN})
    public ZekunResult generateQrCode(@RequestBody GenerateQrCodeRequest request,
        HttpServletResponse response) {
        QrCodeBean qrCodeBean = qrCodeService.checkRequestParams(request);
        ZekunResult result = new ZekunResult<>(ZekunResultType.SUCCESS, null, null);
        OutputStream output = null;
        try {
            output = response.getOutputStream();
            response.setContentType(CONTENT_TYPE_IMAGE);
            response.setStatus(HttpStatus.OK.value());
            qrCodeService.generateQrCode(request, qrCodeBean, output);
        } catch (IOException e) {
            PrintStackTrace.printCallList(e);
            result.setType(ZekunResultType.FAIL);
        }  finally {
            IOUtils.close(output);
        }
        return result;
    }
}
