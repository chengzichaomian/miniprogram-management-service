/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.utils;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 转换工具
 *
 * @since 2022-03-03
 */
public class ConvertUtils {
    /**
     * Byte数组转换成十六进制输出
     *
     * @param bytes bytes
     * @return String string
     */
    public static String toHex(final byte[] bytes) {
        if (bytes == null || bytes.length <= 0) {
            return "";
        }

        StringBuilder stringBuilder = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xFF & b);
            if (hex.length() == 1) {
                stringBuilder.append('0');
            }
            stringBuilder.append(hex);
        }
        return stringBuilder.toString();
    }

    /**
     * To char array hex char [ ]
     *
     * @param bytes bytes
     * @return the char [ ]
     */
    public static char[] toCharArrayHex(final byte[] bytes) {
        if (bytes == null || bytes.length <= 0) {
            return new char[0];
        }

        CharBuffer charBuffer = CharBuffer.allocate(bytes.length * 2);
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xFF & b);
            if (hex.length() == 1) {
                charBuffer.append('0');
            }
            charBuffer.append(hex);
        }
        return charBuffer.array();
    }

    /**
     * 字符串转byte数组
     *
     * @param hex 字符串
     * @return byte[] byte [ ]
     */
    public static byte[] toBytes(String hex) {
        if (hex == null || hex.isEmpty() || hex.length() % 2 != 0) {
            return new byte[0];
        }

        byte[] result = new byte[hex.length() / 2];
        int index = 0;
        for (int i = 0; i < hex.length(); i += 2) {
            result[index++] = (byte) Integer.parseInt(hex.substring(i, i + 2), 16);
        }
        return result;
    }

    /**
     * Byte array 2 char array char [ ]
     *
     * @param bytes bytes
     * @return the char [ ]
     */
    public static char[] byteArray2CharArray(byte[] bytes) {
        ByteBuffer byteBuffer = ByteBuffer.allocate(bytes.length);
        byteBuffer.put(bytes);
        byteBuffer.flip();
        CharBuffer charBUffer = StandardCharsets.UTF_8.decode(byteBuffer);
        return charBUffer.array();
    }

    /**
     * Char array 2 byte array byte [ ]
     *
     * @param chars chars
     * @return the byte [ ]
     */
    public static byte[] charArray2ByteArray(char[] chars) {
        CharBuffer cb = CharBuffer.allocate(chars.length);
        cb.put(chars);
        cb.flip();
        byte[] tmp = StandardCharsets.UTF_8.encode(cb).array();
        byte[] bytes = Arrays.copyOfRange(tmp, 0, chars.length);
        Arrays.fill(tmp, (byte) 0);
        return bytes;
    }

    /**
     * Object转List工具类
     *
     * @param object 对象
     * @param clazz List元素类型
     * @return List
     */
    public static <T> List<T> objectToList(Object object, Class<T> clazz) {
        List<T> result = new ArrayList<>();
        if (object instanceof List<?>) {
            for (Object obj : (List<?>) object) {
                result.add(clazz.cast(obj));
            }
            return result;
        }
        return new ArrayList<>();
    }
}
