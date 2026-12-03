/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.utils.qrcode;

import com.zekun.common.exception.ZekunException;
import com.zekun.common.utils.PrintStackTrace;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import lombok.extern.slf4j.Slf4j;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Hashtable;

import javax.imageio.ImageIO;

/**
 * 二维码工具类
 *
 * @since 2022-4-6
 */
@Slf4j
public class QrCodeUtil {
    private static final String FORMAT_NAME = "JPG";

    private static final int WHITE = 0xFFFFFFFF;

    private static final Charset DEFAULT_CHARSET = StandardCharsets.UTF_8;

    /**
     * 创建图片
     *
     * @param content 内容
     * @param size 尺寸
     * @param color 颜色
     * @return bufferedImage
     * @throws ZekunException 异常处理
     */
    public static BufferedImage createImage(String content, int size, int color) throws ZekunException {
        Hashtable<EncodeHintType, Object> hints = new Hashtable<>();
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
        hints.put(EncodeHintType.CHARACTER_SET, DEFAULT_CHARSET);
        hints.put(EncodeHintType.MARGIN, 0);
        BitMatrix bitMatrix;
        try {
            bitMatrix = new QrCodeWriterSelf().encode(content, BarcodeFormat.QR_CODE, size, size, hints);
        } catch (WriterException e) {
            log.error("Dial code generation operation.");
            PrintStackTrace.printCallList(e);
            throw new ZekunException("ZEKUN.FAIL");
        }
        int width = bitMatrix.getWidth();
        int height = bitMatrix.getHeight();
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        for (int indexX = 0; indexX < width; indexX++) {
            for (int indexY = 0; indexY < height; indexY++) {
                image.setRGB(indexX, indexY, bitMatrix.get(indexX, indexY) ? color : WHITE);
            }
        }
        return image;
    }

    /**
     * 转码处理
     *
     * @param content 内容
     * @param output 输出流
     * @param size 尺寸
     * @param color 颜色
     * @throws ZekunException 异常处理
     * @since 2022-4-7
     */
    public static void encode(String content, OutputStream output, int size, int color) throws ZekunException {
        BufferedImage image = QrCodeUtil.createImage(content, size, color);
        try {
            ImageIO.write(image, FORMAT_NAME, output);
        } catch (IOException e) {
            log.error("Failed to write the image.");
            PrintStackTrace.printCallList(e);
            throw new ZekunException("ZEKUN.FAIL");
        }
    }
}
