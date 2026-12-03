/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.utils.json;

import java.io.IOException;
import java.io.StringReader;
import java.text.Normalizer;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.zekun.common.utils.PrintStackTrace;
import lombok.extern.slf4j.Slf4j;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.google.json.JsonSanitizer;

/**
 * json处理
 *
 * @since 2022-4-7
 */
@Slf4j
public class JsonUtil {
    private static final JsonUtil REF = new JsonUtil();

    private final ZekunObjectMapper serializer = new ZekunObjectMapper();

    private final ZekunObjectMapper deserializer = new ZekunObjectMapper();

    private static ObjectMapper serializationMapper() {
        return REF.serializer;
    }

    private static ObjectMapper deserializationMapper() {
        return REF.deserializer;
    }

    /**
     * Obj 2 json string
     *
     * @param value value
     * @return the string
     * @throws IOException io exception
     * @since 2022-4-7
     */
    public static String obj2json(Object value) throws IOException {
        try {
            return serializationMapper().writeValueAsString(value);
        } catch (IOException ex) {
            PrintStackTrace.printCallList(ex);
            throw ex;
        }
    }

    /**
     * Json 2 obj t
     *
     * @param <T> parameter
     * @param str str
     * @param valueTypeRef value type ref
     * @return the t
     * @throws IOException io exception
     */
    public static <T> T json2obj(String str, TypeReference<T> valueTypeRef) throws IOException {
        try {
            return deserializationMapper().readValue(normalize(str), valueTypeRef);
        } catch (IOException ex) {
            PrintStackTrace.printCallList(ex);
            throw ex;
        }
    }

    /**
     * Json 2 obj t
     *
     * @param <T> parameter
     * @param input input
     * @param clazz clazz
     * @return the t
     * @throws IOException io exception
     */
    public static <T> T json2obj(String input, Class<T> clazz) throws IOException {
        try {
            if (input != null) {
                return deserializationMapper().readValue(new StringReader(normalize(input)), clazz);
            }
            return null;
        } catch (IOException e) {
            log.error("deserialize error.");
            if (e instanceof InvalidFormatException) {
                String typeName = ((InvalidFormatException) e).getTargetType().getTypeName();
                throw new IOException("Cannot deserialize value of type " + typeName);
            }
            throw new IOException("json2obj error");
        }
    }

    /**
     * Normalize string
     *
     * @param origin origin
     * @return the string
     */
    public static String normalize(String origin) {
        if (origin == null) {
            return null;
        }
        String escapedInput = JsonSanitizer.sanitize(origin);
        return Normalizer.normalize(escapedInput, java.text.Normalizer.Form.NFKC);
    }
}
