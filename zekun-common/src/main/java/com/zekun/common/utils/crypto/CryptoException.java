/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.utils.crypto;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 异常
 *
 * @since 2022-03-03
 */
public class CryptoException extends Exception {

    /**
     * FILE_LOG
     */
    private static final Logger FILE_LOG = LoggerFactory.getLogger(CryptoException.class);

    /**
     * Serial version uid
     */
    static final long serialVersionUID = -1L;

    /**
     * Crypto exception
     *
     * @param msg msg
     */
    public CryptoException(String msg) {
        super(msg);
        FILE_LOG.error(msg);
    }

    /**
     * Crypto exception
     *
     * @param msg   msg
     * @param cause cause
     */
    public CryptoException(String msg, Throwable cause) {
        super(msg, cause);
    }
}
