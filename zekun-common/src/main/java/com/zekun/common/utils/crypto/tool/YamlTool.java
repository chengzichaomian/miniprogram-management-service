/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.utils.crypto.tool;

import com.zekun.common.utils.PrintStackTrace;

import lombok.extern.slf4j.Slf4j;

import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import org.yaml.snakeyaml.nodes.Tag;

import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 安全的 YAML 解析工具。
 *
 * <p>安全要点：<b>禁止使用</b>{@code Constructor}/{@code Constructor(Object)}
 * 这类可反序列化任意类的构造器，否则恶意 YAML 中的 {@code !!com.foo.Bar}
 * 标签可触发任意对象实例化（RCE 风险面）。本实现统一使用
 * {@link SafeConstructor}，先把文档解析为纯 {@code Map/List/标量}，再通过反射
 * 把结果填充到目标 Bean 的实例上，只允许目标类自身声明的实例字段被赋值。
 *
 * @since 2022-03-03
 */
@Slf4j
public final class YamlTool {
    private static final String YAML_MAP_TAG = "tag:yaml.org,2002:map";

    private static final int MAX_ALIASES = 50;

    private static final int MAX_CODE_POINTS = 3 * 1024 * 1024;

    private YamlTool() {
    }

    /**
     * 将 YAML 内容解析为指定 Bean。
     *
     * @param <T>     目标类型
     * @param content YAML 文本
     * @param clazz   目标类
     * @return 解析结果
     * @throws CustomerYamlException 解析失败
     */
    public static <T> T parse(String content, Class<T> clazz) throws CustomerYamlException {
        validate(content, clazz);
        return read(content, clazz);
    }

    /**
     * 将 YAML 流解析为指定 Bean。
     *
     * @param <T>         目标类型
     * @param inputStream YAML 流
     * @param clazz       目标类
     * @return 解析结果
     * @throws CustomerYamlException 解析失败
     */
    public static <T> T parse(InputStream inputStream, Class<T> clazz) throws CustomerYamlException {
        return read(inputStream, clazz);
    }

    /**
     * 从字符串读取。
     *
     * @param <T>     目标类型
     * @param content YAML 文本
     * @param clazz   目标类
     * @return 解析结果
     * @throws CustomerYamlException 解析失败
     */
    public static <T> T read(String content, Class<T> clazz) throws CustomerYamlException {
        log.debug("Start to parse yaml content.");
        try {
            Object root = newYaml().load(content);
            T result = bind(root, clazz);
            log.debug("Succeed to parse yaml content.");
            return result;
        } catch (Throwable e) {
            log.error("Failed to parse the yaml content.");
            PrintStackTrace.printCallList(e);
            // 不把内部类名、反射细节透传到外部异常中
            throw new CustomerYamlException("Yaml file syntax error, please see run log for more information.", e);
        }
    }

    /**
     * 从输入流读取。
     *
     * @param <T>         目标类型
     * @param inputStream YAML 流
     * @param clazz       目标类
     * @return 解析结果
     * @throws CustomerYamlException 解析失败
     */
    private static <T> T read(InputStream inputStream, Class<T> clazz) throws CustomerYamlException {
        log.debug("Start to parse yaml stream.");
        try {
            Object root = newYaml().load(inputStream);
            T result = bind(root, clazz);
            log.debug("Succeed to parse yaml stream.");
            return result;
        } catch (Throwable e) {
            log.error("Failed to parse the yaml stream.");
            PrintStackTrace.printCallList(e);
            throw new CustomerYamlException("Yaml file syntax error, please see run log for more information.", e);
        }
    }

    /**
     * 仅做语法与结构校验，不做 Bean 绑定。
     *
     * @param <T>     目标类型
     * @param content YAML 文本
     * @param clazz   目标类
     * @throws CustomerYamlException 校验失败
     */
    public static <T> void validate(String content, Class<T> clazz) throws CustomerYamlException {
        try {
            log.debug("Start to validate yaml content.");
            Object root = newYaml().load(content);
            if (root != null && !(root instanceof Map)) {
                throw new IllegalStateException("Yaml root must be a mapping.");
            }
            log.debug("Succeed to validate yaml content.");
        } catch (Throwable e) {
            log.error("Failed to validate yaml content.");
            PrintStackTrace.printCallList(e);
            throw new CustomerYamlException("Validate yaml file syntax error, please see run log for more information.",
                    e);
        }
    }

    private static Yaml newYaml() {
        LoaderOptions options = new LoaderOptions();
        options.setAllowDuplicateKeys(false);
        options.setMaxAliasesForCollections(MAX_ALIASES);
        options.setCodePointLimit(MAX_CODE_POINTS);
        return new Yaml(new SafeConstructor(options));
    }

    /**
     * 把 SafeConstructor 产出的 Map 递归绑定到目标 Bean。
     * 只对实例字段赋值，跳过静态与 final 字段，字段名大小写需一致。
     */
    @SuppressWarnings("unchecked")
    private static <T> T bind(Object source, Class<T> clazz) throws ReflectiveOperationException {
        if (source == null) {
            return null;
        }
        if (!(source instanceof Map)) {
            throw new IllegalArgumentException("Yaml content does not match the target type.");
        }
        T instance = clazz.getDeclaredConstructor().newInstance();
        Map<String, Object> map = (Map<String, Object>) source;
        for (Field field : clazz.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || Modifier.isFinal(field.getModifiers())) {
                continue;
            }
            if (!map.containsKey(field.getName())) {
                continue;
            }
            Object raw = map.get(field.getName());
            Object converted = convert(raw, field.getType());
            if (converted != null || !field.getType().isPrimitive()) {
                field.setAccessible(true);
                field.set(instance, converted);
            }
        }
        return instance;
    }

    @SuppressWarnings("unchecked")
    private static Object convert(Object raw, Class<?> targetType) throws ReflectiveOperationException {
        if (raw == null) {
            return null;
        }
        if (targetType.isAssignableFrom(raw.getClass())) {
            return raw;
        }
        if (targetType == String.class) {
            return String.valueOf(raw);
        }
        if (targetType == int.class || targetType == Integer.class) {
            return Integer.parseInt(String.valueOf(raw).trim());
        }
        if (targetType == long.class || targetType == Long.class) {
            return Long.parseLong(String.valueOf(raw).trim());
        }
        if (targetType == boolean.class || targetType == Boolean.class) {
            return Boolean.parseBoolean(String.valueOf(raw).trim());
        }
        if (targetType == double.class || targetType == Double.class) {
            return Double.parseDouble(String.valueOf(raw).trim());
        }
        if (raw instanceof Map && !targetType.isInterface() && !Collection.class.isAssignableFrom(targetType)) {
            return bind(raw, targetType);
        }
        if (raw instanceof List && List.class.isAssignableFrom(targetType)) {
            return raw;
        }
        return raw;
    }

    /**
     * YAML 解析异常。
     */
    public static class CustomerYamlException extends Exception {
        public static final long serialVersionUID = 1L;

        public CustomerYamlException(String message) {
            super(message);
        }

        public CustomerYamlException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    /**
     * 保留兼容：仅支持 YAML 内建类型的安全构造器。
     */
    public static class CustomSafeConstructor extends SafeConstructor {
        public CustomSafeConstructor() {
            super(new LoaderOptions());
            // 显式注册 Map 标签，避免查找不到构造器
            this.yamlConstructors.put(new Tag(YAML_MAP_TAG), new SafeConstructor.ConstructYamlMap());
        }
    }
}
