/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.rest;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import org.apache.commons.collections4.CollectionUtils;

import java.net.Socket;
import java.security.cert.CertificateException;
import java.security.cert.X509CRL;
import java.security.cert.X509Certificate;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.net.ssl.SSLEngine;
import javax.net.ssl.X509ExtendedTrustManager;
import javax.net.ssl.X509TrustManager;

/**
 * 功能描述
 *
 * @since 2022-06-02
 */
@Slf4j
@Getter
public class DefaultX509TrustManager extends X509ExtendedTrustManager {
    private final boolean isTrustAll;

    private final Map<String, X509Certificate> trustedCAs;

    private final Set<X509CRL> x509CrlImpls;

    private final List<X509TrustManager> trustManagers;

    /**
     * DefaultX509ExtendedTrustManager
     *
     * @param trustManagers trustManagers
     */
    public DefaultX509TrustManager(List<X509TrustManager> trustManagers) {
        this.isTrustAll = false;
        this.trustedCAs = null;
        this.x509CrlImpls = null;
        this.trustManagers = trustManagers;
    }

    /**
     * DefaultX509ExtendedTrustManager
     *
     * @param isTrustAll isTrustAll
     * @param trustedCAs trustedCAs
     * @param x509CrlImpls x509CrlImpls
     * @param trustManagers trustManagers
     */
    public DefaultX509TrustManager(boolean isTrustAll, Map<String, X509Certificate> trustedCAs,
            Set<X509CRL> x509CrlImpls, List<X509TrustManager> trustManagers) {
        this.isTrustAll = isTrustAll;
        this.trustedCAs = trustedCAs;
        this.x509CrlImpls = x509CrlImpls;
        this.trustManagers = trustManagers;
    }

    @Override
    public void checkClientTrusted(X509Certificate[] chain, String authType, Socket socket)
            throws CertificateException {
        checkTrusted("client", chain, "", "");
    }

    @Override
    public void checkServerTrusted(X509Certificate[] chain, String authType, Socket socket)
            throws CertificateException {
        String remoteIP = socket.getInetAddress().toString();
        String remotePort = Integer.toString(socket.getPort());
        checkTrusted("server", chain, remoteIP, remotePort);
    }

    @Override
    public void checkClientTrusted(X509Certificate[] chain, String authType, SSLEngine engine)
            throws CertificateException {
        checkTrusted("client", chain, "", "");
    }

    @Override
    public void checkServerTrusted(X509Certificate[] chain, String authType, SSLEngine engine)
            throws CertificateException {
        String remoteIP = engine.getPeerHost();
        String remotePort = Integer.toString(engine.getPeerPort());
        checkTrusted("server", chain, remoteIP, remotePort);
    }

    @Override
    public X509Certificate[] getAcceptedIssuers() {
        return new X509Certificate[0];
    }

    @Override
    public void checkClientTrusted(X509Certificate[] chain, String authType) throws CertificateException {
        checkTrusted("client", chain, "", "");
    }

    @Override
    public void checkServerTrusted(X509Certificate[] chain, String authType) throws CertificateException {
        checkTrusted("server", chain, "", "");
    }

    private void checkTrusted(String type, X509Certificate[] xcs, String remoteIP, String remotePort)
            throws CertificateException {
        if (xcs == null || xcs.length == 0) {
            return;
        }

        // 检查所有的有效性
        for (X509Certificate xc : xcs) {
            try {
                xc.checkValidity();
            } catch (CertificateException ex) {
                handleWhenValidateCertFailed(remoteIP, remotePort, xc,
                        "the cert is not valid by notBefore or notAfter");
            }
        }

        // 全信任，不做检查
        if (this.isTrustAll) {
            log.warn("disable https certification verify");
            return;
        }

        // 检查是否被吊销
        if (checkIsRevoked(xcs)) {
            throw new CertificateException("Revoked X509Certificate found");
        }

        // 检查CA
        if (checkCACertsIsTrusted(type, xcs)) {
            return;
        }

        // 检查自签名证书
        checkSelfCertsIsTrusted(type, xcs, remoteIP, remotePort);
    }

    private void checkSelfCertsIsTrusted(String type, X509Certificate[] xcs, String remoteIP, String remotePort)
            throws CertificateException {
        if (type.equalsIgnoreCase("server")) {
            if (xcs.length > 1 || CollectionUtils.isEmpty(trustManagers)) {
                handleWhenValidateCertFailed(remoteIP, remotePort, xcs[0],
                        "Validate server certificate failed caused by invalid trust managers.");
            }

            for (X509TrustManager manager : trustManagers) {
                try {
                    manager.checkServerTrusted(xcs, type);
                    return;
                } catch (CertificateException e) {
                    log.debug("Validate server certificate failed with trustManagers.");
                }
            }

            handleWhenValidateCertFailed(remoteIP, remotePort, xcs[0],
                    "Validate server certificate failed caused by invalid trust managers.");
        }
    }

    /**
     * DefaultX509ExtendedTrustManager will override this function
     *
     * @param remoteIP remoteIP
     * @param remotePort remotePort
     * @param xc xc
     * @param message message
     * @throws CertificateException CertificateException
     */
    protected void handleWhenValidateCertFailed(String remoteIP, String remotePort, X509Certificate xc, String message)
            throws CertificateException {
        throw new CertificateException(message);
    }

    private boolean checkCACertsIsTrusted(String type, X509Certificate[] xcs) {
        // trustedCAs为空则校验失败, 继续进行其他校验
        if (this.trustedCAs == null) {
            return false;
        }
        X509CertVerify verify = new X509CertVerify(this.trustedCAs);
        for (X509Certificate xc : xcs) {
            if (!verify.verify(xc) && type.equals("server")) {
                return false;
            }
        }
        return true;
    }

    /**
     * 判段是否已在吊销列表中
     *
     * @param certificates certificates
     * @return true or false
     */
    private boolean checkIsRevoked(X509Certificate[] certificates) {
        if (x509CrlImpls == null) {
            return false;
        }
        for (X509CRL x509Crl : x509CrlImpls) {
            for (X509Certificate certificate : certificates) {
                if (x509Crl.isRevoked(certificate)) {
                    return true;
                }
            }
        }

        return false;
    }
}
