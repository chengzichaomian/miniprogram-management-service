/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.utils.crypto.sha;

import com.zekun.common.utils.IOUtil;
import com.zekun.common.utils.crypto.ThreadLocalCipherFactory;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * ShaRawCryptUtil
 *
 * @since 2023-01-18
 */
public class ShaRawCryptUtil {
    private static final String MESSAGE_DIGEST_TYPE = "SHA-256";

    private static final String[] SAFE_ALGORITHM = {"SHA-256", "SHA-384", "SHA-512"};

    private static final int BUFFER = 1024 * 8;

    /**
     * 文件摘要hash值
     *
     * @param file 文件
     * @return 文件hash值
     * @throws IOException 异常
     * @throws NoSuchAlgorithmException 异常
     */
    public static String fileSha256RetRaw(File file) throws IOException, NoSuchAlgorithmException {
        return fileHashRetRaw(file, MESSAGE_DIGEST_TYPE);
    }

    /**
     * fileHashRetRaw
     *
     * @param is InputStream
     * @param algorithm String
     * @return String
     * @throws NoSuchAlgorithmException 异常
     * @throws IOException 异常
     */
    public static String fileHashRetRaw(InputStream is, String algorithm) throws NoSuchAlgorithmException, IOException {
        if (is == null) {
            return null;
        }
        byte[] buffer = new byte[BUFFER];
        try {
            if (!isLegalHashAlgorithm(algorithm)) {
                throw new IOException("input algorithm is not valid.");
            }
            MessageDigest md = ThreadLocalCipherFactory.getInstance().getMessageDigest(algorithm);
            int len = 0;
            while ((len = is.read(buffer)) > -1) {
                md.update(buffer, 0, len);
            }
            return byte2hexLower(md.digest());
        } finally {
            IOUtil.closeQuietly(is);
        }
    }

    /**
     * fileHashRetRaw
     *
     * @param file File
     * @param algorithm String
     * @return String
     * @throws IOException 异常
     * @throws NoSuchAlgorithmException 异常
     */
    public static String fileHashRetRaw(File file, String algorithm) throws IOException, NoSuchAlgorithmException {
        if (file == null || !file.exists()) {
            return null;
        }

        InputStream fis = Files.newInputStream(file.toPath());
        return fileHashRetRaw(fis, algorithm);
    }

    private static boolean isLegalHashAlgorithm(String algorithm) {
        for (String alg : SAFE_ALGORITHM) {
            if (alg.equals(algorithm)) {
                return true;
            }
        }
        return false;
    }

    private static String byte2hexLower(byte[] bt) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < bt.length; i++) {
            String stmp = Integer.toHexString(bt[i] & 0XFF);
            if (stmp.length() == 1) {
                sb.append("0");
            }
            sb.append(stmp);
        }
        return sb.toString();
    }
}
