/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.file;

import com.zekun.common.locale.MessageUtils;

/**
 * File 工具类
 *
 * @author Zekun
 * @since 2022-03-11
 */
public interface FileSystemUtil {
    /**
     * 获取US检查的结果
     *
     * @param str 标识
     * @param extend 扩展字段
     * @return 结果描述 us file check result
     */
    static String getUsFileCheckResult(String str, String extend) {
        // 文件校验结果：0：文件校验OK；1：文件路径和名称校验失败；2：文件类型校验失败；3：文件大小校验失败；4：校验文件注入风险异常；9：文件IO异常
        switch (str) {
            case "0":
                return MessageUtils.message("ZEKUN.SUCCESS");
            case "1":
                return MessageUtils.message("ZEKUN.UPLOAD.PATH.NAME.ERROR");
            case "2":
                return MessageUtils.message("ZEKUN.UPLOAD.TYPE.ERROR", extend);
            case "3":
                return MessageUtils.message("ZEKUN.UPLOAD.SIZE.NUMBER.ERROR");
            case "4":
                return MessageUtils.message("ZEKUN.UPLOAD.INJECT.ERROR");
            case "9":
                return MessageUtils.message("ZEKUN.UPLOAD.READ.ERROR");
            default:
                return MessageUtils.message("ZEKUN.UPLOAD.ERROR");
        }
    }
}
