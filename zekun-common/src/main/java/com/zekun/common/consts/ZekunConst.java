/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.consts;

import java.nio.charset.Charset;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 常量定义
 *
 * @since 2022-02-08
 */
public final class ZekunConst {
    /**
     * 字符集
     */
    public static final Charset DEFAULT_CHARSET = Charset.forName("UTF-8");

    /**
     * RSA算法
     */
    public static final String RSA_ALGORITHM = "RSA";

    /**
     * 私钥字段
     */
    public static final String PRIVATE_KEY = "privateKey";

    /**
     * 公钥字段
     */
    public static final String PUBLIC_KEY = "publicKey";

    /**
     * 模数
     */
    public static final String MODULUS = "modulus";

    /**
     * 存储根路径
     */
    public static final String PATH_ROOT = "zekun";

    /**
     * 路径分隔符
     */
    public static final String PATH_SEPARATOR = "/";

    /**
     * 路径签名开头
     */
    public static final String PATH_SIGNATURE = "Signature=";

    /**
     * 下划线
     */
    public static final String UNDERLINE = "_";

    /**
     * 加密属性前缀{zekun}
     */
    public static final String ENCODED_PASSWORD_PRE = "{zekun}";

    /**
     * 需加密的属性
     */
    public static final List<String> ENCODED_PASSWORD = Collections.unmodifiableList(
            Arrays.asList("rest-client.keyStorePassword", "rest-client.trustStorePassword", "spring.datasource.password",
                "zekun.redis.password", "zekun.jwt.secret", "zekun.upload.storage.minio.ak",
                "zekun.upload.storage.minio.sk",
                "zekun.etcd.clusterPassword", "zekun.etcd.keyStorePassword", "zekun.etcd.trustStorePassword"));

    /**
     * 点号
     */
    public static final String DOT = ".";

    /**
     * 逗号
     */
    public static final String COMMA = ",";

    /**
     * 冒号
     */
    public static final String COLON = ":";

    /**
     * 分号
     */
    public static final String SEMICOLON = ";";

    /**
     * 问号
     */
    public static final String QUESTION = "?";

    /**
     * HTTP头
     */
    public static final String HTTP_HEADER = "http://";

    /**
     * HTTPS头
     */
    public static final String HTTPS_HEADER = "https://";

    /**
     * 主包
     */
    public static final int FILE_TYPE_PRIMARY = 0;

    /**
     * 子包
     */
    public static final int FILE_TYPE_SUB = 1;

    /**
     * 主包pacage name
     */
    public static final String ROOT_NAME_PRIMARY = "__APP__";

    /**
     * 文件不设置过期
     */
    public static final int NO_EXPIRATION = 0;

    /**
     * 语言
     */
    public static final String LANG = "lang";

    /**
     * 语言cookie
     */
    public static final String LANG_IN_COOKIE = "u-locale";

    /**
     * session语言信息
     */
    public static final String LANG_IN_SESSION = "lang_in_session";

    /**
     * access-token
     */
    public static final String AT = "access-token";

    /**
     * csrf-token
     */
    public static final String CT = "csrf-token";

    /**
     * site-id
     */
    public static final String SITE_ID = "site-id";

    /**
     * Authorization
     */
    public static final String AUTH = "Authorization";

    /**
     * lifestyle rule
     */
    public static final String RULE = "rule";

    /**
     * storage minio
     */
    public static final String STORAGE_MINIO = "minio";

    /**
     * Not applicable
     */
    public static final String NOT_APPLICABLE = "N/A";

    /**
     * Content-Type
     */
    public static final String CONTENT_TYPE = "Content-Type";

    /**
     * Minio policy key
     */
    public static final String MINIO_POLICY_KEY = "key";

    /**
     * 日志根目录
     */
    public static final String LOG_PATH_ROOT = "logs";

    /**
     * 运维日志目录
     */
    public static final String OM_LOG_PATH = "OM";

    /**
     * transId
     */
    public static final String SRC_TRANS_ID = "srcTransactionID";

    /**
     * 上传logo拼接子串
     */
    public static final String LOGO_DIR = "logo";

    /**
     * 服务端临时文件, 用于存储分片
     */
    public static final String CHUNK_DIR = "tmp";

    /**
     * 分片单位Size
     */
    public static final long CHUNK_SIZE = 1024 * 1024 * 5;

    /**
     * 分片阈值
     */
    public static final long CHUNK_THRESHOLD = 1024 * 1024 * 10;

    /**
     * STRING_UTILS
     */
    private static final String STRING_UTILS = "T(org.apache.commons.lang3.StringUtils).";

    /**
     * EMPTY_FUNC
     */
    private static final String EMPTY_FUNC = "isEmpty";

    /**
     * NOT_EMPTY_FUNC
     */
    private static final String NOT_EMPTY_FUNC = "isNotEmpty";

    /**
     * REPLICA_PROP_NODES
     */
    private static final String REPLICA_PROP_NODES = "('${zekun.redis.replica.nodes:}')";

    /**
     * SENTINEL_PROP_MASTERID
     */
    private static final String SENTINEL_PROP_MASTERID = "('${zekun.redis.sentinel.masterId:}')";

    /**
     * CLUSTER_PROP_NODES
     */
    private static final String CLUSTER_PROP_NODES = "('${zekun.redis.cluster.nodes:}')";

    /**
     * &&操作符
     */
    public static final String AND_OP = "&&";

    /**
     * redis_single bean创建条件
     */
    public static final String SINGLE_CONDITION =
        STRING_UTILS + EMPTY_FUNC + REPLICA_PROP_NODES + AND_OP +
        STRING_UTILS + EMPTY_FUNC + SENTINEL_PROP_MASTERID + AND_OP +
        STRING_UTILS + EMPTY_FUNC + CLUSTER_PROP_NODES;

    /**
     * redis_replica bean创建条件
     */
    public static final String REPLICA_CONDITION =
        STRING_UTILS + NOT_EMPTY_FUNC + REPLICA_PROP_NODES + AND_OP +
        STRING_UTILS + EMPTY_FUNC + SENTINEL_PROP_MASTERID + AND_OP +
        STRING_UTILS + EMPTY_FUNC + CLUSTER_PROP_NODES;

    /**
     * redis_sentinel bean创建条件
     */
    public static final String SENTINEL_CONDITION =
        STRING_UTILS + EMPTY_FUNC + REPLICA_PROP_NODES + AND_OP +
        STRING_UTILS + NOT_EMPTY_FUNC + SENTINEL_PROP_MASTERID + AND_OP +
        STRING_UTILS + EMPTY_FUNC + CLUSTER_PROP_NODES;

    /**
     * redis_cluster bean创建条件
     */
    public static final String CLUSTER_CONDITION =
        STRING_UTILS + EMPTY_FUNC + REPLICA_PROP_NODES + AND_OP +
        STRING_UTILS + EMPTY_FUNC + SENTINEL_PROP_MASTERID + AND_OP +
        STRING_UTILS + NOT_EMPTY_FUNC + CLUSTER_PROP_NODES;

    /**
     * redis_single bean标识
     */
    public static final String REDIS_SINGLE = "redis_single";

    /**
     * redis_replica bean标识
     */
    public static final String REDIS_REPLICA = "redis_replica";

    /**
     * redis_sentinel bean标识
     */
    public static final String REDIS_SENTINEL = "redis_sentinel";

    /**
     * redis_cluster bean标识
     */
    public static final String REDIS_CLUSTER = "redis_cluster";

    /**
     * redis_expired 标志
     */
    public static final String REDIS_EXPIRED = "EXPIRED";

    /**
     * minio_upload_chunk_retry_times minIO上传失败重试次数
     */
    public static final int MINIO_UPLOAD_CHUNK_TRY_TIMES = 2;

    /**
     * 分片上传线程初始化参数maxPoolSize
     */
    public static final int UPLOAD_MAX_POOL_SIZE = 20;

    /**
     * ETCD KEY SUFFIX
     */
    public static final String ETCD_KEY_SUFFIX = "/config/zekun";

    /**
     * URI SEPARATOR
     */
    public static final String URI_SEPARATOR = ",";

    /**
     * 设备id最大长度
     */
    public static final int DEVICE_ID_MAX_LENGTH = 256;

    /**
     * 平台id最大长度
     */
    public static final int PLATFORM_ID_MAX_LENGTH = 32;
}
