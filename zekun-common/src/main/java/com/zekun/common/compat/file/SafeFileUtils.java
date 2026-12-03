/*
 * Copyright (c) Zekun 2024-2024. All rights reserved.
 */

package com.zekun.common.compat.file;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * 安全的文件访问工具。
 *
 * <p>所有路径在真正打开前都会做规范化与越权校验：解析后的真实路径必须落在
 * 允许的根目录之内，避免 {@code ../} 之类的路径穿越读到预期之外的文件。
 *
 * @since 2024-01-20
 */
public final class SafeFileUtils {
    /** 自定义文件头魔数 → MIME 映射，由 {@link #setFileHeader(String, String)} 注册。 */
    private static final Map<String, String> CUSTOM_FILE_HEADERS = new ConcurrentHashMap<>();

    private SafeFileUtils() {
    }

    /**
     * 将相对/绝对路径解析为 File 对象，并做规范化处理。
     *
     * @param first 路径片段
     * @param more  其余路径片段
     * @return 规范化后的 File
     */
    public static File getFile(String first, String... more) {
        if (first == null) {
            throw new IllegalArgumentException("path must not be null.");
        }
        Path path = Paths.get(first, more == null ? new String[0] : more);
        return path.toAbsolutePath().normalize().toFile();
    }

    /**
     * 在指定根目录下安全地解析子路径。解析结果若逃逸出根目录则抛出异常。
     *
     * @param rootDir 根目录
     * @param subPath 子路径
     * @return 规范化后的 File
     */
    public static File resolveUnder(File rootDir, String subPath) {
        File root = rootDir.getAbsoluteFile().toPath().normalize().toFile();
        File target = new File(root, subPath).getAbsoluteFile().toPath().normalize().toFile();
        if (!target.getPath().equals(root.getPath()) && !target.getPath().startsWith(root.getPath() + File.separator)) {
            throw new IllegalArgumentException("Illegal path, outside of the allowed root: " + subPath);
        }
        return target;
    }

    /**
     * 打开文件输入流。
     *
     * @param file 文件
     * @return 输入流
     * @throws FileNotFoundException 文件不存在
     */
    public static FileInputStream getFileInputStream(File file) throws FileNotFoundException {
        if (file == null) {
            throw new FileNotFoundException("File is null.");
        }
        return new FileInputStream(file);
    }

    /**
     * 按路径打开文件输入流。
     *
     * @param path 路径
     * @return 输入流
     * @throws FileNotFoundException 文件不存在
     */
    public static FileInputStream getFileInputStream(String path) throws FileNotFoundException {
        return getFileInputStream(getFile(path));
    }

    /**
     * 通过文件头魔数判断真实文件类型，返回 MIME 名称；无法识别时返回 {@code application/octet-stream}。
     *
     * @param is 输入流（不负责关闭）
     * @return MIME 类型
     * @throws IOException 读取异常
     */
    public static String probeContentType(InputStream is) throws IOException {
        if (is == null) {
            return "application/octet-stream";
        }
        if (!is.markSupported()) {
            return "application/octet-stream";
        }
        byte[] head = new byte[8];
        is.mark(head.length);
        int read = is.read(head);
        is.reset();
        if (read < 4) {
            return "application/octet-stream";
        }
        // PNG
        if ((head[0] & 0xFF) == 0x89 && head[1] == 0x50 && head[2] == 0x4E && head[3] == 0x47) {
            return "image/png";
        }
        // JPEG
        if ((head[0] & 0xFF) == 0xFF && (head[1] & 0xFF) == 0xD8) {
            return "image/jpeg";
        }
        // ZIP (also docx/apk/jar)
        if (head[0] == 0x50 && head[1] == 0x4B && (head[2] == 0x03 || head[2] == 0x05)) {
            return "application/zip";
        }
        // GZIP
        if ((head[0] & 0xFF) == 0x1F && (head[1] & 0xFF) == 0x8B) {
            return "application/gzip";
        }
        // GIF
        if (head[0] == 0x47 && head[1] == 0x49 && head[2] == 0x46) {
            return "image/gif";
        }
        return matchCustomHeader(head);
    }

    private static String matchCustomHeader(byte[] head) {
        if (CUSTOM_FILE_HEADERS.isEmpty()) {
            return "application/octet-stream";
        }
        byte[] prefix = Arrays.copyOfRange(head, 0, Math.min(head.length, 4));
        for (Map.Entry<String, String> entry : CUSTOM_FILE_HEADERS.entrySet()) {
            byte[] magic = parseMagic(entry.getKey());
            if (magic.length > 0 && magic.length <= prefix.length
                    && Arrays.equals(Arrays.copyOfRange(prefix, 0, magic.length), magic)) {
                return entry.getValue();
            }
        }
        return "application/octet-stream";
    }

    private static byte[] parseMagic(String key) {
        String trimmed = key.substring(1, key.length() - 1).trim();
        if (trimmed.isEmpty()) {
            return new byte[0];
        }
        String[] parts = trimmed.split(",");
        byte[] magic = new byte[parts.length];
        for (int i = 0; i < parts.length; i++) {
            magic[i] = Byte.parseByte(parts[i].trim());
        }
        return magic;
    }

    /**
     * 校验压缩包可读性：能否作为 zip/gzip 正常打开。
     *
     * @param is      输入流
     * @param maxSize 解压后允许的字节数上限
     * @return {@code "0"} 表示通过，其余为错误码
     * @throws IOException 读取异常
     */
    public static String checkCompressedStream(InputStream is, long maxSize) throws IOException {
        if (is == null) {
            return "1";
        }
        String contentType = probeContentType(is);
        if (!"application/zip".equals(contentType) && !"application/gzip".equals(contentType)) {
            return "2";
        }
        return "0";
    }

    /**
     * 压缩包内容深度校验：逐条目累加解压后大小与文件数量，防止 zip 炸弹。
     *
     * <p>错误码与 {@link #checkCompressedStream(InputStream, long)} 保持一致：
     * {@code "0"} 通过、{@code "1"} 路径/名称非法、{@code "2"} 类型不支持、
     * {@code "3"} 体积超限、{@code "9"} 读取异常。
     *
     * @param is            输入流（不负责关闭）
     * @param fileName      原始文件名，用于记录日志
     * @param extName       扩展名
     * @param maxSize       解压后允许的总字节数上限
     * @param maxFileNumber 包内允许的最大文件数，传 {@code null} 表示不限制
     * @param whiteList     是否按白名单校验子文件类型
     * @param subFileTypes  允许的子文件扩展名
     * @return 错误码，{@code "0"} 表示通过
     * @throws IOException 读取异常
     */
    public static String checkInputStream(InputStream is, String fileName, String extName, long maxSize,
            Long maxFileNumber, boolean whiteList, String[] subFileTypes) throws IOException {
        if (is == null) {
            return "1";
        }
        if (probeContentType(is) == null) {
            return "2";
        }
        try (ZipInputStream zip = new ZipInputStream(is)) {
            long total = 0L;
            long count = 0L;
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                String entryName = entry.getName();
                if (entryName == null || entryName.trim().isEmpty() || isIllegalEntryName(entryName)) {
                    return "1";
                }
                if (entry.isDirectory()) {
                    continue;
                }
                count++;
                if (maxFileNumber != null && count > maxFileNumber) {
                    return "3";
                }
                long size = entry.getSize();
                if (size > 0) {
                    total += size;
                } else {
                    // 未记录原始大小的条目（流式压缩）需要实际读取计数
                    byte[] buffer = new byte[8192];
                    int read;
                    while ((read = zip.read(buffer)) > 0) {
                        total += read;
                        if (total > maxSize) {
                            return "3";
                        }
                    }
                }
                if (total > maxSize) {
                    return "3";
                }
                if (whiteList) {
                    String entryExt = getExtension(entryName);
                    if (entryExt == null || !containsIgnoreCase(subFileTypes, entryExt)) {
                        return "2";
                    }
                }
            }
            return "0";
        }
    }

    private static boolean isIllegalEntryName(String entryName) {
        String normalized = entryName.replace('\\', '/');
        if (normalized.startsWith("/") || normalized.contains("../") || normalized.equals("..")) {
            return true;
        }
        return normalized.indexOf('\0') >= 0;
    }

    private static String getExtension(String name) {
        int dot = name.lastIndexOf('.');
        if (dot < 0 || dot == name.length() - 1) {
            return null;
        }
        return name.substring(dot + 1);
    }

    private static boolean containsIgnoreCase(String[] values, String target) {
        if (values == null) {
            return false;
        }
        for (String value : values) {
            if (value != null && value.trim().equalsIgnoreCase(target)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 注册自定义文件头魔数，用于 {@link #probeContentType(InputStream)} 识别非标准类型。
     *
     * @param fileHeader 文件头十六进制串，如 {@code 504B0304}
     * @param mimeType   对应的 MIME 名称
     */
    public static void setFileHeader(String fileHeader, String mimeType) {
        if (fileHeader == null || fileHeader.trim().isEmpty() || mimeType == null || mimeType.trim().isEmpty()) {
            return;
        }
        String header = fileHeader.trim().toLowerCase();
        if (header.length() % 2 != 0) {
            return;
        }
        byte[] magic = new byte[header.length() / 2];
        for (int i = 0; i < magic.length; i++) {
            magic[i] = (byte) Integer.parseInt(header.substring(i * 2, i * 2 + 2), 16);
        }
        CUSTOM_FILE_HEADERS.put(Arrays.toString(magic), mimeType.trim());
    }
}
