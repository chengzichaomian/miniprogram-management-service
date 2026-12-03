/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.bean;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * miniapp表映射对象,没有logo文件路径字段
 *
 * @since 2022-06-07
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MiniAppBean extends MiniApp {
    /**
     * 文件存储id
     */
    private String mappStorageId;
}
