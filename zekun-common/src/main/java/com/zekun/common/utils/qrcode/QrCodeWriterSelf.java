/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.utils.qrcode;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.Writer;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.google.zxing.qrcode.encoder.ByteMatrix;
import com.google.zxing.qrcode.encoder.Encoder;
import com.google.zxing.qrcode.encoder.QRCode;

import java.util.Map;

/**
 * Writer实现
 *
 * @since 2022-4-7
 */
public class QrCodeWriterSelf implements Writer {
    private static final int QUIET_ZONE_SIZE = 4;

    private static int drawMinWidth = 0;

    private static int drawMinHeight = 0;

    /**
     * 构造器
     */
    public QrCodeWriterSelf() {
    }

    public static int getDrawMinWidth() {
        return drawMinWidth;
    }

    public static int getDrawMinHeight() {
        return drawMinHeight;
    }

    /**
     * 转码处理
     *
     * @param contents contents
     * @param format 格式
     * @param width 宽度
     * @param height 高度
     * @return bitMatrix
     * @throws WriterException 异常处理
     * @since 2022-4-7
     */
    @Override
    public BitMatrix encode(String contents, BarcodeFormat format, int width, int height) throws WriterException {
        return encode(contents, format, width, height, null);
    }

    /**
     * 转码处理
     *
     * @param contents contents
     * @param format 格式
     * @param width 宽度
     * @param height 高度
     * @param hints hints
     * @return bitMatrix
     * @throws WriterException 异常
     * @since 2022-4-7
     */
    @Override
    public BitMatrix encode(String contents, BarcodeFormat format, int width, int height, Map<EncodeHintType, ?> hints)
            throws WriterException {
        if (contents.isEmpty()) {
            throw new IllegalArgumentException("Found empty contents");
        } else if (format != BarcodeFormat.QR_CODE) {
            throw new IllegalArgumentException("Can only encode QR_CODE, but got ".concat(String.valueOf(format)));
        } else if (width >= 0 && height >= 0) {
            ErrorCorrectionLevel errorCorrectionLevel = ErrorCorrectionLevel.L;
            int quietZone = QUIET_ZONE_SIZE;
            if (hints != null) {
                if (hints.containsKey(EncodeHintType.ERROR_CORRECTION)) {
                    errorCorrectionLevel = ErrorCorrectionLevel.valueOf(
                            hints.get(EncodeHintType.ERROR_CORRECTION).toString());
                }
                if (hints.containsKey(EncodeHintType.MARGIN)) {
                    quietZone = Integer.parseInt(hints.get(EncodeHintType.MARGIN).toString());
                }
            }
            return renderResult(Encoder.encode(contents, errorCorrectionLevel, hints), width, height, quietZone);
        } else {
            throw new IllegalArgumentException("Requested dimensions are too small: " + width + 'x' + height);
        }
    }

    /**
     * renderResult
     *
     * @param code code
     * @param width 宽度
     * @param height 高度
     * @param quietZone quietZone
     * @return bitMatrix
     * @since 2022-4-7
     */
    private static BitMatrix renderResult(QRCode code, int width, int height, int quietZone) {
        ByteMatrix input = code.getMatrix();
        if (input == null) {
            throw new IllegalStateException();
        }
        // 系统计算的最小尺寸
        int inputWidth = input.getWidth();
        int inputHeight = input.getHeight();
        drawMinWidth = inputWidth;
        drawMinHeight = inputHeight;
        int qrWidth = inputWidth + (quietZone << 1);
        int qrHeight = inputHeight + (quietZone << 1);
        int outputWidth = Math.max(width, qrWidth);
        int outputHeight = Math.max(height, qrHeight);

        // 用于放大的倍率，因为类型为int，存在余值。白边取0
        int multiple = Math.min(outputWidth / qrWidth, outputHeight / qrHeight);

        outputWidth = Math.multiplyExact(qrWidth, multiple); // 减小空白区域，重新设置二维码宽度
        outputHeight = Math.multiplyExact(qrHeight, multiple); // 减小空白区域，重新设置二维码高度

        int leftPadding = 0;
        int topPadding = 0;

        BitMatrix output = new BitMatrix(outputWidth, outputHeight);
        int inputVertical = 0;
        for (int outputY = topPadding; inputVertical < inputHeight; outputY += multiple, ++inputVertical) {
            int inputHorizontal = 0;
            for (int outputX = leftPadding; inputHorizontal < inputWidth; outputX += multiple, ++inputHorizontal) {
                if (input.get(inputHorizontal, inputVertical) == 1) {
                    output.setRegion(outputX, outputY, multiple, multiple);
                }
            }
        }
        return output;
    }
}
