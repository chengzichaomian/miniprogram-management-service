/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.service.keymanagement;

import com.zekun.common.result.ZekunResult;
import com.zekun.common.result.ZekunResultBuilder;
import com.zekun.common.result.ZekunResultType;
import com.zekun.common.consts.ZekunConst;
import com.zekun.common.ctx.ZekunConfigContext;
import com.zekun.common.utils.crypto.rsa.RsaCryptUtil;
import com.zekun.common.utils.crypto.tool.CryptoTool;
import com.zekun.server.bean.ConfigInfoBean;
import com.zekun.server.service.ConfigManagementService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Map;

/**
 * KeyManagementService
 *
 * @since 2023-01-18
 */
@Service
@Slf4j
public class KeyManagementServiceImpl implements KeyManagementService {
    @Autowired
    ConfigManagementService configManagementService;

    /**
     * 新增秘钥配置
     *
     * @return 更新成功或失败
     * @since 2023-1-13
     */
    @Override
    @Transactional(timeout = 10)
    public ZekunResult insertKeysInfo() {
        Map<String, String> keyPair = keyPairCheck();
        if (keyPair.isEmpty()) {
            return ZekunResultBuilder.failed(ZekunResultType.FAIL);
        }
        boolean res = insertKeys(keyPair, ZekunConst.PRIVATE_KEY);
        if (res) {
            res = insertKeys(keyPair, ZekunConst.PUBLIC_KEY);
        }
        if (res) {
            res = insertKeys(keyPair, ZekunConst.MODULUS);
        }
        if (res) {
            return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
        }
        return ZekunResultBuilder.failed(ZekunResultType.FAIL);
    }

    /**
     * 更新秘钥配置信息
     *
     * @return 更新成功或失败
     * @since 2023-1-13
     */
    @Override
    @Transactional(timeout = 10)
    public ZekunResult updateKeysInfo() {
        if (!ZekunConfigContext.get().getUploadSignature()) {
            log.error("The signature function is not enabled in the system.");
            return ZekunResultBuilder.failed(ZekunResultType.FAIL);
        }
        Map<String, String> keyPair = keyPairCheck();
        if (keyPair.isEmpty()) {
            return ZekunResultBuilder.failed(ZekunResultType.FAIL);
        }
        boolean res = updateKeys(keyPair, ZekunConst.PRIVATE_KEY);
        if (res) {
            res = updateKeys(keyPair, ZekunConst.PUBLIC_KEY);
        }
        if (res) {
            res = updateKeys(keyPair, ZekunConst.MODULUS);
        }
        if (res) {
            return ZekunResultBuilder.successWithoutData(ZekunResultType.SUCCESS);
        }
        return ZekunResultBuilder.failed(ZekunResultType.FAIL);
    }

    private Map<String, String> keyPairCheck() {
        Map<String, String> keyPair = null;
        try {
            keyPair = RsaCryptUtil.generateRsaKeyPair();
        } catch (NoSuchAlgorithmException e) {
            log.error("Failed to generate the signature key.");
        }
        if (keyPair == null || keyPair.isEmpty()) {
            log.error("keyPair map is empty.");
        }
        return keyPair;
    }

    private boolean insertKeys(Map<String, String> keyPair, String keyName) {
        ConfigInfoBean keyConfig = configManagementService.getConfigInfoByName(keyName);
        if (keyConfig != null) {
            log.warn(keyName + " already exist.");
            return false;
        }
        ConfigInfoBean privateKeyConfig = new ConfigInfoBean();
        privateKeyConfig.setConfigName(keyName);
        String value = keyPair.get(keyName);
        // 私钥加密存储
        if (ZekunConst.PRIVATE_KEY.equals(keyName)) {
            value = CryptoTool.encrypt(value);
            privateKeyConfig.setIsEncrypted(1);
        } else {
            privateKeyConfig.setIsEncrypted(0);
        }
        privateKeyConfig.setConfigValue(value);
        privateKeyConfig.setDescription(keyName + " for file signature.");
        privateKeyConfig.setCreateTime(Instant.now());
        configManagementService.insertConfigInfo(privateKeyConfig);
        return true;
    }

    private boolean updateKeys(Map<String, String> keyPair, String keyName) {
        ConfigInfoBean keyConfig = configManagementService.getConfigInfoByName(keyName);
        if (keyConfig == null) {
            log.error(keyName + " not found.");
            return false;
        }
        String value = keyPair.get(keyName);
        // 私钥加密存储
        if (ZekunConst.PRIVATE_KEY.equals(keyName)) {
            value = CryptoTool.encrypt(value);
            keyConfig.setIsEncrypted(1);
        } else {
            keyConfig.setIsEncrypted(0);
        }
        keyConfig.setConfigValue(value);
        keyConfig.setModifyTime(Instant.now());
        configManagementService.updateConfigInfo(keyConfig);
        return true;
    }
}
