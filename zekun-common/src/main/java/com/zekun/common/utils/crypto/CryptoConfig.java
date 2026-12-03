/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.utils.crypto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 功能描述
 *
 * @since 2022-03-03
 */
@Getter
@Setter
public class CryptoConfig {
    /**
     * Hash config
     */
    private HashConfig hashConfig;

    /**
     * Cipher config
     */
    private CipherConfig cipherConfig;

    /**
     * algorithm identification
     */
    private Algorithm algorithm;

    /**
     * HashConfig
     */
    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class HashConfig { // 不要调整字段顺序

        /**
         * supportedAlg
         */
        private static Set<String> supportedAlg = new HashSet<>();

        static {
            supportedAlg.add("PBKDF2WithHmacSHA256");
        }

        /**
         * Preferred alg
         */
        private String preferredAlg;

        /**
         * Preferred iter count
         */
        private int preferredIterCount;

        /**
         * Preferred length
         */
        private int preferredLength;

        /**
         * Gets preferred alg *
         *
         * @return the preferred alg
         * @throws CryptoException crypto exception
         */
        public String getPreferredAlg() throws CryptoException {
            if (supportedAlg.contains(preferredAlg)) {
                return preferredAlg;
            }
            throw new CryptoException("unsupported algorithm: " + preferredAlg);
        }
    }

    /**
     * CipherConfig
     */
    @Getter
    @Setter
    public static class CipherConfig {
        /**
         * supportedAlg
         */
        private static Set<String> supportedAlg = new HashSet<>();

        static {
            supportedAlg.add("AES/GCM/PKCS5Padding");
        }

        /**
         * Preferred alg
         */
        private String preferredAlg;

        /**
         * Preferred key id
         */
        private String preferredKeyId;

        /**
         * Keys
         */
        private List<KeyConfig> keys;

        /**
         * Gets key config *
         *
         * @param keyId 类型
         * @return KeyConfig key config
         */
        public KeyConfig getKeyConfig(String keyId) {
            if (keys == null || keyId == null) {
                return null;
            }
            return keys.stream().filter(cfg -> keyId.equals(cfg.getId())).findFirst().orElse(null);
        }

        /**
         * Gets preferred key config *
         *
         * @return KeyConfig preferred key config
         */
        public KeyConfig getPreferredKeyConfig() {
            return getKeyConfig(preferredKeyId);
        }

        /**
         * Gets preferred alg *
         *
         * @return the preferred alg
         * @throws CryptoException crypto exception
         */
        public String getPreferredAlg() throws CryptoException {
            if (supportedAlg.contains(preferredAlg)) {
                return preferredAlg;
            }
            throw new CryptoException("unsupported algorithm: " + preferredAlg);
        }
    }

    /**
     * KeyConfig
     */
    @Getter
    @Setter
    public static class KeyConfig {
        /**
         * Id
         */
        private String id;

        /**
         * Root factory
         */
        private String rootFactory;

        /**
         * Work key cipher
         */
        private String workKeyCipher;
    }

    /**
     * Algorithm
     */
    @Getter
    @Setter
    public static class Algorithm {
        /**
         * RSA_PSS_SIGNATURE
         */
        private String rsaPssSignatrue;
    }
}
