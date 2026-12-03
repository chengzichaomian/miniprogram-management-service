/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.pagedata;

import java.util.List;


import lombok.Data;

/**
 * 分页帮助类
 *
 * @since 2023-8-1
 */
@Data
public class PageHelp {
    /**
     * 归整页面数据
     *
     * @param infoList 参数
     * @param pagination 参数
     * @return 集合
     */
    public static <T> List<T> interceptPageListData(List<T> infoList, Pagination pagination) {
        Integer page = pagination.getPage();
        Integer pageSize = pagination.getPageSize();
        Integer total = pagination.getEntryCount();

        Integer fromIndex = (page - 1) * pageSize;

        if (fromIndex < 0 || fromIndex > total - 1) {
            fromIndex = 0;
        }

        Integer toIndex = Math.addExact(fromIndex, pageSize);

        if (total <= toIndex) {
            toIndex = total;
        }

        return infoList.subList(fromIndex, toIndex);
    }
}
