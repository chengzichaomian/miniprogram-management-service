/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.utils.crypto.tool;

import com.zekun.common.utils.ConvertUtils;
import com.zekun.common.utils.PrintStackTrace;
import com.zekun.common.utils.crypto.Base64Tool;
import com.zekun.common.utils.crypto.Consts;
import com.zekun.common.utils.crypto.CryptoConfig;
import com.zekun.common.utils.crypto.CryptoException;
import com.zekun.common.utils.crypto.algorithm.AESCrypto;
import com.zekun.common.utils.crypto.algorithm.AESCryptoFactory;
import com.zekun.common.compat.file.SafeFileUtils;

import lombok.extern.slf4j.Slf4j;

import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * 功能描述
 *
 * @since 2022-03-03
 */
@Slf4j
public class Crypto {
    /**
     * CIPHER_SPLIT
     */
    public static final String CIPHER_SPLIT = ":";

    /**
     * 根密钥组件
     */
    private static final byte[] ROOT_KEY_COMPONENT = new byte[16];

    /**
     * 派生根密钥的盐值
     */
    private static final byte[] IV_BYTES = new byte[16];

    /**
     * Cipher config file
     */
    private final String cipherConfigFile;

    /**
     * Cipher config
     */
    private CryptoConfig.CipherConfig cipherConfig;

    /**
     * Algorithm
     */
    private CryptoConfig.Algorithm algorithm;

    /**
     * Has init cipher config
     */
    private boolean hasInitCipherConfig = false;

    /**
     * Has init cipher config
     */
    private boolean hasInitAlgorithm = false;

    static {
        ROOT_KEY_COMPONENT[0] = (byte) 0x97;
        ROOT_KEY_COMPONENT[1] = (byte) 0x0C;
        ROOT_KEY_COMPONENT[2] = (byte) 0x90;
        ROOT_KEY_COMPONENT[3] = (byte) 0x71;
        ROOT_KEY_COMPONENT[4] = (byte) 0x00;
        ROOT_KEY_COMPONENT[5] = (byte) 0x8D;
        ROOT_KEY_COMPONENT[6] = (byte) 0xD3;
        ROOT_KEY_COMPONENT[7] = (byte) 0x2C;
        ROOT_KEY_COMPONENT[8] = (byte) 0xDE;
        ROOT_KEY_COMPONENT[9] = (byte) 0xAE;
        ROOT_KEY_COMPONENT[10] = (byte) 0x8A;
        ROOT_KEY_COMPONENT[11] = (byte) 0xFE;
        ROOT_KEY_COMPONENT[12] = (byte) 0x6D;
        ROOT_KEY_COMPONENT[13] = (byte) 0x24;
        ROOT_KEY_COMPONENT[14] = (byte) 0xF3;
        ROOT_KEY_COMPONENT[15] = (byte) 0xEE;

        IV_BYTES[0] = (byte) 0xFC;
        IV_BYTES[1] = (byte) 0x95;
        IV_BYTES[2] = (byte) 0x2F;
        IV_BYTES[3] = (byte) 0x33;
        IV_BYTES[4] = (byte) 0xBC;
        IV_BYTES[5] = (byte) 0x2C;
        IV_BYTES[6] = (byte) 0xDD;
        IV_BYTES[7] = (byte) 0x61;
        IV_BYTES[8] = (byte) 0x29;
        IV_BYTES[9] = (byte) 0x3C;
        IV_BYTES[10] = (byte) 0x3F;
        IV_BYTES[11] = (byte) 0x26;
        IV_BYTES[12] = (byte) 0x92;
        IV_BYTES[13] = (byte) 0xFC;
        IV_BYTES[14] = (byte) 0x61;
        IV_BYTES[15] = (byte) 0x33;
    }

    /**
     * Crypto
     */
    public Crypto() {
        this.cipherConfigFile = Consts.CIPHER_CONFIG_FILE_PATH;
    }

    /**
     * Crypto
     *
     * @param cipherFilePath cipher file path
     */
    public Crypto(String cipherFilePath) {
        this.cipherConfigFile = cipherFilePath;
    }

    /**
     * 加密工具
     *
     * @param plainText 待加密明文
     * @return 返回密文 ：  格式是 algId:keyId:cipherText 。cipherText经Base64解码后为IV与cipher的字节拼接
     * @throws CryptoException 加密失败时抛异常
     */
    public String encryptData(String plainText) throws CryptoException {
        if (plainText == null || plainText.isEmpty()) {
            return StringUtils.EMPTY;
        }

        byte[] plainByteArray = plainText.getBytes(Consts.ENCODING);
        String text = encryptData(plainByteArray);
        Arrays.fill(plainByteArray, (byte) 0);
        return text;
    }

    /**
     * 加密工具
     *
     * @param plainByteArray 待加密明文
     * @return 返回密文 ：  格式是 algId:keyId:cipherText 。cipherText经Base64解码后为IV与cipher的字节拼接
     * @throws CryptoException 加密失败时抛异常
     */
    public String encryptData(byte[] plainByteArray) throws CryptoException {
        if (plainByteArray == null || plainByteArray.length == 0) {
            return StringUtils.EMPTY;
        }

        CryptoConfig.CipherConfig config = getCipherConfig();
        CryptoConfig.KeyConfig keyConfig = getCipherKeyConfig(config);

        byte[] keyBytes = exportKeyBytes(keyConfig);
        AESCrypto aesCrypto = AESCryptoFactory.getInstance(config.getPreferredAlg());

        byte[] cipherBytes = aesCrypto.encryptData(plainByteArray, keyBytes);
        Arrays.fill(keyBytes, (byte) 0);
        return buildCipherText(config.getPreferredAlg(), config.getPreferredKeyId(), cipherBytes);
    }

    /**
     * Build cipher text string
     *
     * @param algId alg id
     * @param keyId key id
     * @param cipher cipher
     * @return the string
     */
    private String buildCipherText(String algId, String keyId, byte[] cipher) {
        if (cipher.length == 0) {
            return StringUtils.EMPTY;
        }
        return algId + CIPHER_SPLIT + keyId + CIPHER_SPLIT + Base64Tool.encode(cipher);
    }

    /**
     * 解密工具
     *
     * @param cipherText 待解密的密文。格式是 algId:keyId:cipherText 。cipherText经Base64解码后为IV与cipher的字节拼接                   为了保持兼容，旧的密文格式中， 只有cipherText
     * @return 解密后的明文 string
     * @throws CryptoException crypto exception
     */
    public String decryptData(String cipherText) throws CryptoException {
        byte[] plainText = decodeData2ByteArray(cipherText);
        return new String(plainText, StandardCharsets.UTF_8);
    }

    /**
     * 解密工具
     *
     * @param cipherText 待解密的密文。格式是 algId:keyId:cipherText 。cipherText经Base64解码后为IV与cipher的字节拼接                   为了保持兼容，旧的密文格式中， 只有cipherText
     * @return 解密后的明文 char [ ]
     * @throws CryptoException crypto exception
     */
    public char[] secureDecryptData(String cipherText) throws CryptoException {
        byte[] plainText = decodeData2ByteArray(cipherText);
        return ConvertUtils.byteArray2CharArray(plainText);
    }

    /**
     * 生成随机的工作密钥
     *
     * @param rootFactory root factory
     * @return 加密过的工作密钥 random work key cipher
     * @throws CryptoException 加密异常
     */
    public String getRandomWorkKeyCipher(String rootFactory) throws CryptoException {
        String hexWorkKeyCipher = PBKDF2Tool.getSalt();
        CryptoConfig.CipherConfig config = getCipherConfig();
        CryptoConfig.KeyConfig keyConfig;
        if (rootFactory == null) {
            keyConfig = config.getPreferredKeyConfig();
            if (keyConfig == null) {
                throw new CryptoException("cipher key is not exist");
            }
        } else {
            keyConfig = new CryptoConfig.KeyConfig();
            keyConfig.setRootFactory(rootFactory);
        }
        return config.getPreferredAlg() + CIPHER_SPLIT + Base64Tool.encode(
                exportEncryptedKeyByte(keyConfig, ConvertUtils.toBytes(hexWorkKeyCipher), config.getPreferredAlg()));
    }

    /**
     * 使用新的根密钥加密工作密钥
     *
     * @param rootFactory 新的根密钥
     * @return 16进制工作密钥 work key cipher by new root factory
     * @throws CryptoException 加密异常
     */
    public String getWorkKeyCipherByNewRootFactory(String rootFactory) throws CryptoException {
        CryptoConfig.CipherConfig config = getCipherConfig();
        CryptoConfig.KeyConfig keyConfig = config.getPreferredKeyConfig();
        if (keyConfig == null) {
            throw new CryptoException("cipher key is not exist");
        }
        byte[] keyBytes = exportKeyBytes(keyConfig);
        CryptoConfig.KeyConfig newKeyConfig = new CryptoConfig.KeyConfig();
        newKeyConfig.setRootFactory(rootFactory);
        return config.getPreferredAlg() + CIPHER_SPLIT + Base64Tool.encode(
                exportEncryptedKeyByte(newKeyConfig, keyBytes, config.getPreferredAlg()));
    }

    /**
     * Gets cipher config *
     *
     * @return the cipher config
     * @throws CryptoException crypto exception
     */
    public synchronized CryptoConfig.CipherConfig getCipherConfig() throws CryptoException {
        if (cipherConfig == null) {
            if (hasInitCipherConfig) {
                throw new CryptoException("cipher config is not exist");
            }
            loadCipherConfig(cipherConfigFile);
        }
        return cipherConfig;
    }

    /**
     * Gets algorithm *
     *
     * @return algorithm
     * @throws CryptoException crypto exception
     */
    public synchronized CryptoConfig.Algorithm getAlgorithm() throws CryptoException {
        if (algorithm == null) {
            if (hasInitAlgorithm) {
                throw new CryptoException("Algorithm is not exist");
            }
            loadAlgorithm(cipherConfigFile);
        }
        return algorithm;
    }

    /**
     * Decode data 2 byte array byte [ ]
     *
     * @param cipherText cipher text
     * @return the byte [ ]
     * @throws CryptoException crypto exception
     */
    private byte[] decodeData2ByteArray(String cipherText) throws CryptoException {
        if (cipherText == null) {
            return new byte[0];
        }

        String algId;
        String keyId;
        String cipherBase64;
        String[] split = cipherText.split(CIPHER_SPLIT);
        if (split.length == 3) {
            algId = split[0];
            keyId = split[1];
            cipherBase64 = split[2];
        } else {
            // 数据兼容，只有cipherText没有algId和keyId时使用偏好项
            CryptoConfig.CipherConfig config = getCipherConfig();
            algId = config.getPreferredAlg();
            keyId = config.getPreferredKeyId();
            cipherBase64 = cipherText;
        }

        byte[] keyBytes = getKeyBytes(keyId);
        AESCrypto aesCrypto = AESCryptoFactory.getInstance(algId);

        return aesCrypto.decryptData(cipherBase64, keyBytes);
    }

    /**
     * Get key bytes byte [ ]
     *
     * @param keyId key id
     * @return the byte [ ]
     * @throws CryptoException crypto exception
     */
    private byte[] getKeyBytes(String keyId) throws CryptoException {
        CryptoConfig.CipherConfig config = getCipherConfig();
        CryptoConfig.KeyConfig keyConfig = config.getKeyConfig(keyId);
        if (keyConfig == null) {
            throw new CryptoException("cipher key is not exist");
        }

        return exportKeyBytes(keyConfig);
    }

    /**
     * Export key bytes byte [ ]
     *
     * @param keyConfig key config
     * @return the byte [ ]
     * @throws CryptoException crypto exception
     */
    private byte[] exportKeyBytes(CryptoConfig.KeyConfig keyConfig) throws CryptoException {
        byte[] rootKey = exportRootKey(keyConfig);

        String[] split = keyConfig.getWorkKeyCipher().split(CIPHER_SPLIT);
        if (split.length != 2) {
            throw new CryptoException("work key is incorrect");
        }
        AESCrypto aesCrypto = AESCryptoFactory.getInstance(split[0]);
        byte[] secret = aesCrypto.decryptData(split[1], rootKey);
        Arrays.fill(rootKey, (byte) 0);
        return secret;
    }

    /**
     * Compute root factory byte [ ]
     *
     * @param dynamicRootKeyComponent dynamic root key component
     * @param rootKeyComponent root key component
     * @return the byte [ ]
     */
    private static byte[] computeRootFactory(byte[] dynamicRootKeyComponent, byte[] rootKeyComponent) {
        int length = rootKeyComponent.length;
        byte[] rootFactory = new byte[length];
        for (int i = 0; i < length; i++) {
            rootFactory[i] = (byte) (dynamicRootKeyComponent[i] ^ rootKeyComponent[i]);
        }

        return rootFactory;
    }

    /**
     * Load cipher config *
     *
     * @param cipherConfigFilePath cipher config file path
     * @throws CryptoException crypto exception
     */
    private void loadCipherConfig(String cipherConfigFilePath) throws CryptoException {
        this.hasInitCipherConfig = true;
        validateCipherConfigFile(cipherConfigFilePath);

        try (FileInputStream fileInputStream = SafeFileUtils.getFileInputStream(cipherConfigFilePath)) {
            CryptoConfig cryptoConfig = YamlTool.parse(fileInputStream, CryptoConfig.class);
            if (cryptoConfig == null || cryptoConfig.getCipherConfig() == null) {
                throw new CryptoException("cipher config is missed");
            }
            this.cipherConfig = cryptoConfig.getCipherConfig();
        } catch (IOException | YamlTool.CustomerYamlException e) {
            PrintStackTrace.printCallList(e);
            throw new CryptoException("Load cipher config file failed. ");
        }
    }

    /**
     * Load Algorithm *
     *
     * @param cipherConfigFilePath cipher config file path
     * @throws CryptoException crypto exception
     */
    private void loadAlgorithm(String cipherConfigFilePath) throws CryptoException {
        this.hasInitAlgorithm = true;
        validateCipherConfigFile(cipherConfigFilePath);

        try (FileInputStream fileInputStream = SafeFileUtils.getFileInputStream(cipherConfigFilePath)) {
            CryptoConfig cryptoConfig = YamlTool.parse(fileInputStream, CryptoConfig.class);
            if (cryptoConfig == null || cryptoConfig.getAlgorithm() == null) {
                throw new CryptoException("Algorithm is missed");
            }
            this.algorithm = cryptoConfig.getAlgorithm();
        } catch (IOException | YamlTool.CustomerYamlException e) {
            PrintStackTrace.printCallList(e);
            throw new CryptoException("Load algorithm failed. " + e.getClass().getName());
        }
    }

    /**
     * Validate cipher config file *
     *
     * @param cipherConfigFilePath cipher config file path
     * @throws CryptoException crypto exception
     */
    private void validateCipherConfigFile(String cipherConfigFilePath) throws CryptoException {
        File configFile = SafeFileUtils.getFile(cipherConfigFilePath);

        if (!configFile.exists()) {
            throw new CryptoException("cipher config file is not exist. file: " + configFile.getName());
        }
    }

    /**
     * Export encrypted key byte byte [ ]
     *
     * @param keyConfig key config
     * @param keyBytes key bytes
     * @param preferredAlg preferred alg
     * @return the byte [ ]
     * @throws CryptoException crypto exception
     */
    private byte[] exportEncryptedKeyByte(CryptoConfig.KeyConfig keyConfig, byte[] keyBytes, String preferredAlg)
            throws CryptoException {
        byte[] rootKey = exportRootKey(keyConfig);

        AESCrypto aesCrypto = AESCryptoFactory.getInstance(preferredAlg);
        byte[] workCipher = aesCrypto.encryptData(keyBytes, rootKey);
        Arrays.fill(rootKey, (byte) 0);
        return workCipher;
    }

    /**
     * Export root key byte [ ]
     *
     * @param keyConfig key config
     * @return the byte [ ]
     * @throws CryptoException crypto exception
     */
    private byte[] exportRootKey(CryptoConfig.KeyConfig keyConfig) throws CryptoException {
        byte[] dynamicRootKeyComponent = ConvertUtils.toBytes(keyConfig.getRootFactory());
        if (dynamicRootKeyComponent.length != ROOT_KEY_COMPONENT.length) {
            throw new CryptoException("the root factory is incorrect");
        }

        byte[] rootFactoryBytes = computeRootFactory(dynamicRootKeyComponent, ROOT_KEY_COMPONENT);

        String rootFactory = new String(rootFactoryBytes, StandardCharsets.UTF_8);
        return PBKDF2Crypto.genPBKDF2(rootFactory, IV_BYTES, Consts.AES_ITERATION_COUNT, Consts.AES_ROOT_KEY_LENGTH,
                Consts.AES_ROOT_HASH_ALG);
    }

    /**
     * Gets cipher key config *
     *
     * @param config config
     * @return the cipher key config
     * @throws CryptoException crypto exception
     */
    private CryptoConfig.KeyConfig getCipherKeyConfig(CryptoConfig.CipherConfig config) throws CryptoException {
        CryptoConfig.KeyConfig keyConfig = config.getPreferredKeyConfig();
        if (keyConfig == null) {
            throw new CryptoException("cipher key is not exist");
        }
        return keyConfig;
    }
}
