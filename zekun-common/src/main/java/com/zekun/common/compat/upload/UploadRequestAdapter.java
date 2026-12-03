/*
 * Copyright (c) Zekun 2024-2024. All rights reserved.
 */

package com.zekun.common.compat.upload;

import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.multipart.support.StandardServletMultipartResolver;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

/**
 * 从 {@link HttpServletRequest} 中提取上传文件的适配器。
 *
 * <p>业务层的控制器历史上统一接收 {@code HttpServletRequest}，再从中取出全部
 * multipart 文件。本适配器保持这一调用方式不变，内部改用 Spring 标准的
 * {@link StandardServletMultipartResolver} 解析，因此不再依赖任何私有上传组件。
 *
 * <p>用法：
 * <pre>{@code
 * UploadedFile[] files = UploadRequestAdapter.resolveFiles(request);
 * }</pre>
 *
 * @since 2024-01-20
 */
public final class UploadRequestAdapter {
    private static final StandardServletMultipartResolver RESOLVER = new StandardServletMultipartResolver();

    private final HttpServletRequest request;

    private final UploadedFile[] files;

    private UploadRequestAdapter(HttpServletRequest request, UploadedFile[] files) {
        this.request = request;
        this.files = files;
    }

    /**
     * 包装原始请求，便于业务层一次性取出参数与文件。
     *
     * @param request 原始请求
     * @return 适配器；request 为 null 时返回 null
     */
    public static UploadRequestAdapter wrap(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        List<UploadedFile> result = new ArrayList<>();
        HttpServletRequest effective = request;
        if (!(request instanceof MultipartHttpServletRequest) && RESOLVER.isMultipart(request)) {
            effective = RESOLVER.resolveMultipart(request);
        }
        if (effective instanceof MultipartHttpServletRequest) {
            for (List<MultipartFile> list : ((MultipartHttpServletRequest) effective).getMultiFileMap().values()) {
                for (MultipartFile f : list) {
                    if (f != null && !f.isEmpty()) {
                        result.add(UploadedFile.of(f));
                    }
                }
            }
        }
        return new UploadRequestAdapter(effective, result.toArray(new UploadedFile[0]));
    }

    /**
     * 提取请求中的所有上传文件；非 multipart 请求返回空数组。
     *
     * @param request 原始请求
     * @return 上传文件数组，顺序与请求中一致
     */
    public static UploadedFile[] resolveFiles(HttpServletRequest request) {
        UploadRequestAdapter adapter = wrap(request);
        return adapter == null ? new UploadedFile[0] : adapter.files;
    }

    /**
     * 提取首个上传文件，没有则返回 {@code null}。
     *
     * @param request 原始请求
     * @return 首个文件或 null
     */
    public static UploadedFile firstFile(HttpServletRequest request) {
        UploadedFile[] files = resolveFiles(request);
        return files.length == 0 ? null : files[0];
    }

    /**
     * 当前请求中的全部文件。
     *
     * @return 文件数组
     */
    public UploadedFile[] getMultipartFiles() {
        return files;
    }

    /**
     * 获取表单普通参数。
     *
     * @param name 参数名
     * @return 参数值
     */
    public String getParameter(String name) {
        return request == null ? null : request.getParameter(name);
    }

    /**
     * 获取表单参数全部取值（同名多值场景）。
     *
     * @param name 参数名
     * @return 参数值数组
     */
    public String[] getParameterValues(String name) {
        return request == null ? null : request.getParameterValues(name);
    }

    /**
     * 原始请求。
     *
     * @return HttpServletRequest
     */
    public HttpServletRequest unwrap() {
        return request;
    }
}
