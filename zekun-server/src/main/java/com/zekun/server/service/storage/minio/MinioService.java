/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.server.service.storage.minio;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.stereotype.Service;

import com.zekun.common.consts.ZekunConst;
import com.zekun.common.ctx.ZekunContext;
import com.zekun.common.log.annotation.ProcessLog;
import com.zekun.common.redis.RedisCacheEnum;
import com.zekun.common.redis.RedisCacheManager;
import com.zekun.common.utils.MiniAppUtils;
import com.zekun.server.bean.hostapp.miniappmanagement.PreSignedUploadInfo;
import com.zekun.server.enums.StorageType;
import com.zekun.server.utils.MinioUtil;

import io.minio.GetBucketLifecycleArgs;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MinioClient;
import io.minio.ObjectWriteResponse;
import io.minio.PostPolicy;
import io.minio.RemoveObjectsArgs;
import io.minio.Result;
import io.minio.SetBucketLifecycleArgs;
import io.minio.errors.ErrorResponseException;
import io.minio.errors.InsufficientDataException;
import io.minio.errors.InternalException;
import io.minio.errors.InvalidResponseException;
import io.minio.errors.ServerException;
import io.minio.errors.XmlParserException;
import io.minio.messages.DeleteError;
import io.minio.messages.DeleteObject;
import io.minio.messages.Expiration;
import io.minio.messages.LifecycleConfiguration;
import io.minio.messages.LifecycleRule;
import io.minio.messages.RuleFilter;
import io.minio.messages.Status;
import io.minio.http.Method;
import lombok.extern.slf4j.Slf4j;

import static com.zekun.common.utils.crypto.sha.ShaRawCryptUtil.fileSha256RetRaw;

import com.google.common.util.concurrent.ThreadFactoryBuilder;

/**
 * 文件上传 minio
 *
 * @since 2022-10-11
 */
@Slf4j
@Service
@ProcessLog
public class MinioService {

    @Autowired
    private MinioConfigProperties minioConfig;

    @Autowired(required = false)
    @Qualifier("minio-client")
    private MinioClient minioClient;

    @Autowired
    private RedisCacheManager redisCacheManager;

    /**
     * 上传对象
     *
     * @param objectKey 文件路径
     * @param file 文件
     * @return ObjectWriteResponse
     */
    public ObjectWriteResponse uploadObject(String objectKey, File file) {
        if (!file.exists() || file.length() == 0) {
            log.error("UploadObject path is empty");
        }

        String bucketName = minioConfig.getBucketName();
        ObjectWriteResponse writeResponse = null;

        try {
            if (file.length() < ZekunConst.CHUNK_THRESHOLD) {
                writeResponse = MinioUtil.putObject(bucketName, file, objectKey);
            } else {
                writeResponse = multiPartUpload(objectKey, file);
            }

        } catch (IOException e) {
            log.error("minIO uploadObject meet error.");
        }
        return writeResponse;
    }

    /**
     * 分片上传
     *
     * @param objectKey 最终的文件路径
     * @param file 文件
     * @return ObjectWriteResponse
     * @throws IOException IOException
     */
    public ObjectWriteResponse multiPartUpload(String objectKey, File file) throws IOException {
        final String accountFolder = ZekunContext.getAccountId();
        String chunkFolder = null;

        try {
            chunkFolder = fileSha256RetRaw(file);
        } catch (NoSuchAlgorithmException e) {
            log.error("fetch sha256 meet error.");
        }

        String chunksPath = createChunksPath(accountFolder, chunkFolder);
        String key = accountFolder + ZekunConst.COLON + chunkFolder;

        List<String> chunks = fileSplitWithNio(file, chunksPath);
        boolean uploadFinish = uploadChunks(accountFolder, chunkFolder, chunks, key);
        ObjectWriteResponse objectWriteResponse = null;
        if (uploadFinish) {
            // 上传成功
            objectWriteResponse = MinioUtil.merge(accountFolder, chunkFolder, minioConfig.getBucketName(), objectKey);
            evitProgress(key);
            if (chunkFolder != null) {
                FileUtils.deleteDirectory(new File(chunkFolder));
            }
            MinioUtil.clear(accountFolder, chunkFolder);
            log.info("finish clear buckets, redis entry, tmpchunks");
        }
        return objectWriteResponse;
    }

    /**
     * 通过NIO对文件切片
     *
     * @param file 文件
     * @param targetPath 服务端临时文件路径
     * @return 分片名称
     */
    private List<String> fileSplitWithNio(File file, String targetPath) {
        File target = new File(targetPath);
        if (!target.exists()) {
            if (target.mkdirs()) {
                log.info("mkdirs success");
            } else {
                log.error("mkdirs fail");
            }
        }
        List<String> fileNames = new LinkedList<>();

        long size = ZekunConst.CHUNK_SIZE;
        long startPoint = 0;
        long fileLength = file.length();
        int num = (int) Math.ceil(fileLength * 1.0 / ZekunConst.CHUNK_SIZE);

        try (FileInputStream inputStream = new FileInputStream(file);
                FileChannel inputChannel = inputStream.getChannel()) {
            for (int i = 1; i <= num; i++) {
                String fileName = targetPath + ZekunConst.PATH_SEPARATOR + i;
                fileNames.add(fileName);
                if (new File(fileName).exists()) {
                    startPoint += size;
                    continue;
                }
                try (FileOutputStream outputStream = new FileOutputStream(fileName);
                        FileChannel outputChannel = outputStream.getChannel()) {
                    inputChannel.transferTo(startPoint, size, outputChannel);
                    startPoint += size;
                }
            }
        } catch (Exception e) {
            log.error("split file with Nio meet error.");
        }
        return fileNames;
    }

    /**
     * 判断Redis中是否存在进度文件, 如果不存在, 则新建一个进度
     *
     * @param key Key
     * @return 上传进度
     */
    private Set<Integer> fetchProgress(String key) {
        return MinioUtil.str2Set(redisCacheManager.get(RedisCacheEnum.FILE_UPLOAD_PROGRESS, key, 0));
    }

    /**
     * 刷新Redis中的进度文件
     *
     * @param key Key
     * @param set 进度文件
     */
    private void refreshProgress(String key, Set<Integer> set) {
        redisCacheManager.set(RedisCacheEnum.FILE_UPLOAD_PROGRESS, key, MinioUtil.set2Str(set), 10 * 60);
    }

    /**
     * 逻辑过期
     *
     * @param key key
     */
    private void evitProgress(String key) {
        String progress = redisCacheManager.get(RedisCacheEnum.FILE_UPLOAD_PROGRESS, key, 0);
        redisCacheManager.set(RedisCacheEnum.FILE_UPLOAD_PROGRESS, key,
                ZekunConst.REDIS_EXPIRED + ZekunConst.COLON + progress, 10 * 60);
    }

    /**
     * 并发上传分片
     *
     * @param tmpBucketName 临时桶
     * @param tmpObjectName 临时对象
     * @param chunks 分片集合
     * @param key key
     * @return boolean
     */
    private boolean uploadChunks(String tmpBucketName, String tmpObjectName, List<String> chunks, String key) {
        MinioUtil.createBucket(tmpBucketName);
        Set<Integer> progress = fetchProgress(key);
        ThreadFactory namedThreadFactory = new ThreadFactoryBuilder().setNameFormat("upload-file-minio-executor-%d").build();
        ExecutorService executorService = new ThreadPoolExecutor(chunks.size(), chunks.size(),
            0L, TimeUnit.MILLISECONDS, new LinkedBlockingQueue<>(chunks.size()), namedThreadFactory);
        // 并发进行上传
        for (int i = 1; i <= chunks.size(); i++) {
            if (!progress.contains(i)) {
                int chunkId = i;
                executorService.execute(() -> {
                    File chunk = new File(chunks.get(chunkId - 1));
                    ObjectWriteResponse resp = null;
                    int time = 0;
                    while (resp == null && time < ZekunConst.MINIO_UPLOAD_CHUNK_TRY_TIMES) {
                        // 如果失败则重试
                        resp = MinioUtil.putObject(tmpBucketName, chunk,
                                tmpObjectName + ZekunConst.PATH_SEPARATOR + chunkId);
                        time++;
                    }
                    if (resp != null) {
                        progress.add(chunkId);
                        // 更新进度
                        refreshProgress(key, progress);
                        log.info("upload chunk " + chunkId + " to minIO and update redis successfully");
                    }
                });
            }
        }

        // 等待上传完成
        executorService.shutdown();
        while (!executorService.isTerminated()) {
            try {
                executorService.awaitTermination(100, TimeUnit.MILLISECONDS);
            } catch (InterruptedException e) {
                log.error("upload chunks meet error.");
            }
        }
        return progress.size() == chunks.size();
    }

    private String createChunksPath(String accountFolder, String chunksFolder) {
        StringBuilder chunksPath = new StringBuilder();
        chunksPath.append(ZekunConst.PATH_SEPARATOR);
        chunksPath.append(ZekunConst.CHUNK_DIR);
        chunksPath.append(ZekunConst.PATH_SEPARATOR);
        chunksPath.append(accountFolder);
        chunksPath.append(ZekunConst.PATH_SEPARATOR);
        chunksPath.append(chunksFolder);
        return chunksPath.toString();
    }

    /**
     * 生成 ObjectKey
     *
     * @param fileDir 文件存储子目录
     * @param fileName 文件名
     * @return String
     */
    public String createObjectKey(String fileDir, String fileName) {
        StringBuilder minioObjectKey = new StringBuilder();
        minioObjectKey.append(ZekunConst.PATH_ROOT);
        minioObjectKey.append(ZekunConst.PATH_SEPARATOR);
        minioObjectKey.append(fileDir);
        minioObjectKey.append(ZekunConst.PATH_SEPARATOR);
        minioObjectKey.append(fileName);
        return minioObjectKey.toString();
    }

    /**
     * 设置过期时间
     *
     * @param prefixs 对象前缀列表
     * @param expirationTime 多少天后过期
     */
    public void setObjectExpirationTime(List<String> prefixs, int expirationTime) {
        String bucketName = minioConfig.getBucketName();
        LifecycleConfiguration config = getLifecycleConfiguration(minioClient, bucketName);
        List<LifecycleRule> rules = new LinkedList<>();
        if (config != null) {
            rules = new LinkedList<>(config.rules());
        }
        for (String prefix : prefixs) {
            LifecycleRule rule = new LifecycleRule(Status.ENABLED, null,
                    new Expiration((ZonedDateTime) null, expirationTime, null), new RuleFilter(prefix),
                    ZekunConst.RULE + ZekunConst.UNDERLINE + MiniAppUtils.getUUID(), null, null, null);
            rules.add(rule);
        }
        config = new LifecycleConfiguration(rules);
        try {
            minioClient.setBucketLifecycle(SetBucketLifecycleArgs.builder().bucket(bucketName).config(config).build());
        } catch (ErrorResponseException | InsufficientDataException | InternalException | InvalidKeyException |
                 InvalidResponseException | IOException | NoSuchAlgorithmException | ServerException |
                 XmlParserException e) {
            log.error("Set minio lifecycleConfiguration for bucket '{}' error.", bucketName);
        }
    }

    private LifecycleConfiguration getLifecycleConfiguration(MinioClient client, String bucketName) {
        LifecycleConfiguration config = null;
        try {
            config = client.getBucketLifecycle(GetBucketLifecycleArgs.builder().bucket(bucketName).build());
        } catch (ServerException | InsufficientDataException | ErrorResponseException | IOException |
                 NoSuchAlgorithmException | InvalidKeyException | InvalidResponseException | XmlParserException |
                 InternalException e) {
            log.error("Get minio lifecycleConfiguration for bucket '{}' error.", bucketName);
        }
        return config;
    }

    /**
     * 删除对象
     *
     * @param objectKeys 文件key
     */
    public void deleteObjects(List<String> objectKeys) {
        List<DeleteObject> deleteObjects = new LinkedList<>();
        String bucketName = minioConfig.getBucketName();
        for (String objectKey : objectKeys) {
            deleteObjects.add(new DeleteObject(objectKey));
        }
        Iterable<Result<DeleteError>> results = minioClient.removeObjects(
                RemoveObjectsArgs.builder().bucket(bucketName).objects(deleteObjects).build());
        for (Result<DeleteError> result : results) {
            DeleteError error = null;
            try {
                error = result.get();
                log.error("Error in deleting object '{}' of bucket '{}'; {}", error.objectName(), error.bucketName(),
                        error.message());
            } catch (ErrorResponseException | InsufficientDataException | InternalException | InvalidKeyException |
                     InvalidResponseException | IOException | NoSuchAlgorithmException | ServerException |
                     XmlParserException e) {
                log.error("Error in getting result for deleting");
            }
        }
    }

    /**
     * 获取带签名的对象访问地址（下载鉴权开启时使用）
     *
     * @param objectKey 文件key
     * @param domain 对外访问域名
     * @param expires 签名有效期（秒）
     * @return 带签名的对象地址
     */
    public String getObjectUrlWithSign(String objectKey, String domain, long expires) {
        String bucketName = minioConfig.getBucketName();
        try {
            String signedUrl = minioClient.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
                    .method(Method.GET)
                    .bucket(bucketName)
                    .object(objectKey)
                    .expiry((int) expires)
                    .build());
            if (domain == null || domain.isEmpty()) {
                return signedUrl;
            }
            // 配置了访问域名时，用自定义域名替换 endpoint 部分并保留签名串
            int index = signedUrl.indexOf(ZekunConst.QUESTION);
            if (index < 0) {
                return domain + ZekunConst.PATH_SEPARATOR + objectKey;
            }
            return domain + ZekunConst.PATH_SEPARATOR + objectKey + signedUrl.substring(index);
        } catch (ErrorResponseException | InsufficientDataException | InternalException | InvalidKeyException
                 | InvalidResponseException | IOException | NoSuchAlgorithmException | ServerException
                 | XmlParserException e) {
            log.error("Get presigned object url error for '{}'.", objectKey);
            return domain + ZekunConst.PATH_SEPARATOR + objectKey;
        }
    }

    /**
     * 获取临时上传所需的信息
     *
     * @param fileName 文件名
     * @param expires 预签名的上传URL过期时间
     * @return PreSignedUploadInfo 用于临时上传的数据
     */
    public PreSignedUploadInfo getTempUploadUrl(String fileName, long expires) {
        String bucketName = minioConfig.getBucketName();
        String endpoint = minioConfig.getEndpoint();

        PostPolicy policy = new PostPolicy(bucketName, ZonedDateTime.now().plusSeconds(expires));
        // 处理 objectKey
        StringBuilder objectKeyBuilder = new StringBuilder();
        objectKeyBuilder.append(ZekunConst.LOG_PATH_ROOT)
                .append(ZekunConst.PATH_SEPARATOR)
                .append(ZekunConst.OM_LOG_PATH)
                .append(ZekunConst.PATH_SEPARATOR)
                .append(fileName);
        policy.addEqualsCondition(ZekunConst.MINIO_POLICY_KEY, objectKeyBuilder.toString());
        // 处理Content-Type
        Optional<MediaType> mediaType = MediaTypeFactory.getMediaType(fileName);
        String contentType = String.valueOf(mediaType.orElse(MediaType.APPLICATION_OCTET_STREAM));
        policy.addStartsWithCondition(ZekunConst.CONTENT_TYPE, contentType);

        Map<String, String> formData = null;
        try {
            formData = minioClient.getPresignedPostFormData(policy);
            // formData中必须添加ContentType和key，与policy中配置的一致
            formData.put(ZekunConst.CONTENT_TYPE, contentType);
            formData.put(ZekunConst.MINIO_POLICY_KEY, objectKeyBuilder.toString());
        } catch (ErrorResponseException | InsufficientDataException | InternalException | InvalidKeyException |
                 InvalidResponseException | IOException | NoSuchAlgorithmException | ServerException |
                 XmlParserException e) {
            log.error("Error in getting presigned post formData");
        }

        String url = endpoint + ZekunConst.PATH_SEPARATOR + bucketName;
        Map<String, String> uploadHeaders = new HashMap<>();
        uploadHeaders.put(ZekunConst.CONTENT_TYPE, MediaType.MULTIPART_FORM_DATA_VALUE);
        return new PreSignedUploadInfo(StorageType.MINIO, HttpMethod.POST, url, uploadHeaders, formData);
    }
}
