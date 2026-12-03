/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.utils;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import com.zekun.common.consts.ZekunConst;

import io.minio.BucketExistsArgs;
import io.minio.ComposeObjectArgs;
import io.minio.ComposeSource;
import io.minio.ListObjectsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.ObjectWriteResponse;
import io.minio.PutObjectArgs;
import io.minio.RemoveBucketArgs;
import io.minio.RemoveObjectArgs;
import io.minio.Result;
import io.minio.StatObjectArgs;
import io.minio.errors.ErrorResponseException;
import io.minio.errors.InsufficientDataException;
import io.minio.errors.InternalException;
import io.minio.errors.InvalidResponseException;
import io.minio.errors.ServerException;
import io.minio.errors.XmlParserException;
import io.minio.messages.Item;
import lombok.extern.slf4j.Slf4j;

/**
 * MinIO工具类
 *
 * @since 2023.8.14
 */
@Slf4j
@Component
public class MinioUtil {

    private static MinioClient minioClient;

    @Autowired(required = false)
    @Qualifier("minio-client")
    private MinioClient minioClientService;

    /**
     * 注入minioClient
     */
    @PostConstruct
    public void init() {
        minioClient = minioClientService;
    }

    /**
     * 上传file至Minio目标桶的目标目录
     *
     * @param bucketName 目标桶
     * @param file 上传文件(<=5MB)
     * @param objectName 目标目录
     * @return ObjectWriteResponse
     */
    public static ObjectWriteResponse putObject(String bucketName, File file, String objectName) {
        ObjectWriteResponse objectWriteResponse = null;
        try (InputStream inputStream = Files.newInputStream(file.toPath())) {
            objectWriteResponse = minioClient.putObject(PutObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectName)
                    .stream(inputStream, inputStream.available(), -1)
                    .build());
        } catch (ServerException | InsufficientDataException | ErrorResponseException | IOException |
                 NoSuchAlgorithmException | InvalidKeyException | InvalidResponseException | XmlParserException |
                 InternalException e) {
            log.error("putObject " + objectName + " to bucket " + bucketName + " meet error. then retry");
        }
        return objectWriteResponse;
    }

    /**
     * 合并临时桶的分片 => zekun桶
     *
     * @param tmpBucketName 临时桶
     * @param tmpFileName 临时桶下分片所在的目录
     * @param zekunBucketName 目标桶
     * @param fileName 目标文件
     * @return ObjectWriteResponse
     */
    public static ObjectWriteResponse merge(String tmpBucketName, String tmpFileName, String zekunBucketName,
            String fileName) {
        ObjectWriteResponse objectWriteResponse = null;
        try {
            log.info("start merge chunks.");
            List<Integer> fileNames = getFileNames(tmpBucketName, tmpFileName);
            List<ComposeSource> sourceObjectList = new ArrayList<>(fileNames.size());
            String filePrefix = tmpFileName + ZekunConst.PATH_SEPARATOR;
            if (!fileNames.isEmpty()) {
                Collections.sort(fileNames);
                for (Integer name : fileNames) {
                    sourceObjectList.add(
                            ComposeSource.builder().bucket(tmpBucketName).object(filePrefix + name).build());
                }
            }

            objectWriteResponse = minioClient.composeObject(ComposeObjectArgs.builder()
                    .bucket(zekunBucketName)
                    .object(fileName)
                    .sources(sourceObjectList)
                    .build());
            log.info("finish merge chunks.");
        } catch (Exception e) {
            log.error("merge chunks meet error.");
        }
        return objectWriteResponse;
    }

    /**
     * 新建Minio桶
     *
     * @param bucketName 桶名称
     */
    public static void createBucket(String bucketName) {
        if (bucketExists(bucketName)) {
            return;
        }
        try {
            minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
        } catch (Exception e) {
            log.error("MinioUtil create bucket meet error.");
        }
    }

    /**
     * 清理临时桶
     *
     * @param bucketName 桶
     * @param folderName 目录
     */
    public static void clear(String bucketName, String folderName) {
        deleteFolder(bucketName, folderName + ZekunConst.PATH_SEPARATOR);
        if (isEmpty(bucketName)) {
            log.info("bucket " + bucketName + " is empty");
            deleteBucket(bucketName);
            log.info("delete bucket " + bucketName + " successfully");
        }
    }

    /**
     * 删除指定桶
     *
     * @param bucketName minIO桶名
     */
    public static void deleteBucket(String bucketName) {
        try {
            minioClient.removeBucket(RemoveBucketArgs.builder().bucket(bucketName).build());
        } catch (Exception e) {
            log.error("deleteBucket meet error.");
        }
    }

    /**
     * 删除指定目录
     *
     * @param bucketName 桶名
     * @param folderName 目录名
     */
    public static void deleteFolder(String bucketName, String folderName) {
        if (!checkFolderIsExist(bucketName, folderName)) {
            log.info(bucketName + " " + folderName + " is not exists");
            return;
        }

        List<Integer> fileNames;
        try {
            fileNames = getFileNames(bucketName, folderName);
            if (!fileNames.isEmpty()) {
                for (Integer name : fileNames) {
                    deleteObject(bucketName, folderName + name);
                }
            }
            minioClient.removeObject(RemoveObjectArgs.builder().bucket(bucketName).object(folderName).build());
            log.info("delete folder " + folderName + " successfully");
        } catch (Exception e) {
            log.error("deleteFolder meet error.");
        }
    }

    /**
     * 删除指定文件
     *
     * @param bucketName 桶名
     * @param objectName 目录名
     */
    public static void deleteObject(String bucketName, String objectName) {
        if (!checkFileIsExist(bucketName, objectName)) {
            log.info("object is not exists");
            return;
        }
        try {
            minioClient.removeObject(RemoveObjectArgs.builder().bucket(bucketName).object(objectName).build());
        } catch (Exception e) {
            log.error("deleteFile meet error.");
        }
    }

    /**
     * 判断该桶是否存在
     *
     * @param bucketName 桶名
     * @return 如果存在，返回true
     */
    public static boolean bucketExists(String bucketName) {
        try {
            return minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
        } catch (Exception e) {
            log.error("MinioUtil check bucket exists meet error.");
        }
        return true;
    }

    /**
     * 判断文件是否存在
     *
     * @param bucketName 桶名称
     * @param objectName 文件名称, 如果要带文件夹请用 / 分割, 例如 /help/index.html
     * @return true存在, 反之
     */
    public static boolean checkFileIsExist(String bucketName, String objectName) {
        try {
            minioClient.statObject(StatObjectArgs.builder().bucket(bucketName).object(objectName).build());
        } catch (Exception e) {
            return false;
        }
        return true;
    }

    /**
     * 判断文件夹是否存在
     *
     * @param bucketName 桶名称
     * @param folderName 文件夹名称
     * @return true存在, 反之
     */
    public static boolean checkFolderIsExist(String bucketName, String folderName) {
        try {
            Iterable<Result<Item>> results = minioClient.listObjects(
                    ListObjectsArgs.builder().bucket(bucketName).prefix(folderName).recursive(false).build());
            for (Result<Item> result : results) {
                Item item = result.get();
                if (item.isDir() && folderName.equals(item.objectName())) {
                    return true;
                }
            }
        } catch (Exception e) {
            return false;
        }
        return true;
    }

    /**
     * 判断桶是否为空
     *
     * @param bucketName 桶名
     * @return 如果桶为空，返回true
     */
    public static boolean isEmpty(String bucketName) {
        Iterable<Result<Item>> results = minioClient.listObjects(ListObjectsArgs.builder().bucket(bucketName).build());
        return !results.iterator().hasNext();
    }

    /**
     * string转为Set对象
     *
     * @param str 整数序列，以分号为分隔符
     * @return 整数集合
     */
    public static Set<Integer> str2Set(String str) {
        if (str == null || str.isEmpty()) {
            return new HashSet<>();
        }
        if (str.startsWith(ZekunConst.REDIS_EXPIRED)) {
            return new HashSet<>();
        }
        String[] arr = str.split(ZekunConst.SEMICOLON);
        Set<Integer> set = new HashSet<>(arr.length);
        for (String num : arr) {
            set.add(Integer.parseInt(num));
        }
        return set;
    }

    /**
     * Set对象序列化为string
     *
     * @param set 整数集合
     * @return 整数序列，以分号为分隔符
     */
    public static String set2Str(Set<Integer> set) {
        StringBuilder sb = new StringBuilder();
        for (Integer str : set) {
            sb.append(str);
            sb.append(ZekunConst.SEMICOLON);
        }
        sb.deleteCharAt(sb.length() - 1);
        return sb.toString();
    }

    /**
     * 获取指定桶的内容
     *
     * @param bucketName 桶名
     * @param folder 目录
     * @return 对象名集合
     * @throws Exception 异常
     */
    private static List<Integer> getFileNames(String bucketName, String folder) throws Exception {
        Iterable<Result<Item>> objects = minioClient.listObjects(
                ListObjectsArgs.builder().bucket(bucketName).prefix(folder).recursive(true).build());
        Iterator<Result<Item>> iterator = objects.iterator();
        List<Integer> items = new ArrayList<>();
        while (iterator.hasNext()) {
            Item item = iterator.next().get();
            String name = item.objectName();
            name = name.substring(name.lastIndexOf(ZekunConst.PATH_SEPARATOR) + 1);
            items.add(Integer.valueOf(name));
        }
        return items;
    }

}