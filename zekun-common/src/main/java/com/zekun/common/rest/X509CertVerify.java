/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.rest;

import lombok.extern.slf4j.Slf4j;

import org.apache.commons.lang3.StringUtils;

import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.PublicKey;
import java.security.SignatureException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.Arrays;
import java.util.Map;

/**
 * X509证书验证
 *
 * @since 2020-07-06
 */
@Slf4j
public final class X509CertVerify {
    private final Map<String, X509Certificate> trustedCAs;

    public X509CertVerify(Map<String, X509Certificate> trustedCAs) {
        this.trustedCAs = trustedCAs;
    }

    /**
     * 验证证书是否满足CA签发要求
     *
     * @param xc 证书
     * @return 是否通过
     */
    public boolean verify(X509Certificate xc) {
        // 需要拿issue的publicKey来验证
        String issueName = xc.getIssuerDN().getName();
        String subjectName = xc.getSubjectDN().getName();
        // 根CA或证书
        if (StringUtils.equals(issueName, subjectName)) {
            // 检查对端证书的根CA证书是否是一个本地受信的根CA证书（即本地的受信根证书列表中是否含有该根证书，
            // 主要是检查本地受信根证书列表中是否能匹配上“颁发者主题+颁发机构密钥标识符”这两个字段；
            // 另外还要验证根证书的扩展属性中“基本限制”属性是否包括“CA”，以及“密钥用法”中是否包括“证书签名”属性）。
            X509Certificate root = this.trustedCAs.get(issueName);
            if (root == null) {
                log.error("not found CA cert, cert name = {}", issueName);
                return false;
            }

            String oid = "2.5.29.14"; // 2.5.29.14 SubjectKeyIdentifier
            if (!Arrays.equals(root.getExtensionValue(oid), xc.getExtensionValue(oid))) {
                log.error("invalid SubjectKeyIdentifier in {}", issueName);
                return false;
            }

            return isCaCert(xc);
        } else {
            // 如果有中级CA，则还需检查中级CA合法性，具体验证中级CA的：
            // a.首先检查其上级CA证书是否在本系统的受信CA证书列表中；
            // b.使用上级CA的公钥验证中级CA证书中签名的正确性；
            // c.验证中级CA证书的“基本限制”扩展域是否标明为“CA” ，“密钥用法”扩展域中是否包含“证书签名”；
            // 由于检查的CA是读取本地受信的证书(参见isCaCert方法实现)，而不是从服务端传入的，C项肯定是满足的
            X509Certificate parent = this.trustedCAs.get(issueName);
            if (parent == null) {
                log.error("not found CA cert, cert name = {}", issueName);
                return false;
            }

            try {
                // 拿上级的证书公钥验证本级的证书签名正确性
                PublicKey publicKey = parent.getPublicKey();
                if (publicKey != null) {
                    xc.verify(publicKey);
                    return true;
                } else {
                    log.error("not found CA cert public key, cert name = {}", issueName);
                }
            } catch (CertificateException | NoSuchAlgorithmException | InvalidKeyException //
                     | NoSuchProviderException | SignatureException ingore) {
                log.warn("verify CA cert failed, cert name = {}, error = {}", subjectName, ingore.getMessage());
            }
            return false;
        }
    }

    /**
     * 判断一个证书是否CA
     *
     * @param cert 证书
     * @return 是否CA
     */
    public static boolean isCaCert(X509Certificate cert) {
        // OID 2.5.29.19 BasicConstraints
        // OID 2.5.29.15 KeyUsage
        // 验证证书的扩展属性中“基本限制”属性是否包括“CA”，以及“密钥用法”中是否包括“证书签名”属性）
        String name = cert.getSubjectDN().getName();
        // 参见getBasicConstraints实现，大于-1，首先是存在属性CA
        boolean isCa = cert.getBasicConstraints() > -1;
        if (!isCa) {
            log.warn("invalid CA cert, it is not contain CA in basic constraints extension, cert name = {}", name);
        }

        // DIGITAL_SIGNATURE 0
        // NON_REPUDIATION 1
        // KEY_ENCIPHERMENT 2
        // DATA_ENCIPHERMENT 3
        // KEY_AGREEMENT 4
        // KEY_CERTSIGN 5
        // CRL_SIGN 6
        // ENCIPHER_ONL 7
        // DECIPHER_ONLY 8
        boolean[] keyUsage = cert.getKeyUsage();
        int keyCertSign = 5;
        boolean isCertSign = keyUsage != null && keyUsage.length > keyCertSign && keyUsage[keyCertSign];
        if (!isCertSign) {
            log.warn("invalid CA cert, it is not contain key cert sign in key usage extension, cert name = {}", name);
        }
        return isCa && isCertSign;
    }
}