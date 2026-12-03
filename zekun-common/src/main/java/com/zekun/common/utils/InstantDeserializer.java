/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.utils;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.time.Instant;

/**
 * String => Instant
 *
 * @author Zekun
 * @since 2022-03-04
 */
@Slf4j
public class InstantDeserializer extends JsonDeserializer<Instant> {
    private static final int INDEX_OF_DOT = 19;

    @Override
    public Instant deserialize(JsonParser jp, DeserializationContext deCtx) throws IOException {
        String inputStr = jp.getValueAsString();
        if (inputStr == null) {
            return null;
        }
        Instant instant = null;
        try {
            if (inputStr.indexOf(".") <= INDEX_OF_DOT) { // "2022-03-05T10:53:30.123Z"
                inputStr = inputStr.substring(0, INDEX_OF_DOT) + ".000Z";
            }
            instant = Instant.parse(inputStr);
        } catch (RuntimeException e) {
            PrintStackTrace.printCallList(e);
            throw new IOException("Instant parse error.Check the time format, eg: 2022-03-05T10:53:30.234Z");
        }
        return instant;
    }
}
