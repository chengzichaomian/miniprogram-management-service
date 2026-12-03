/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.etcd;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;
import lombok.Setter;

import java.util.Optional;

/**
 * define etcd config item value model
 *
 * @since 2023-11-15
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Setter
@Getter
public class ConfigItemValue {
    /**
     * config item key
     */
    private String key;

    /**
     * config item value type, see {@link ConfigItemValueType}
     */
    @JsonProperty("ValueType")
    private int valueType;

    /**
     * config item int value
     */
    @JsonProperty("IntValue")
    private int intValue;

    /**
     * config item bool value
     */
    @JsonProperty("BoolValue")
    private boolean boolValue;

    /**
     * config item string value
     */
    @JsonProperty("StrValue")
    private String strValue;

    /**
     * retrieve item value by value type
     *
     * @return item value
     */
    @JsonIgnore
    public Object getValue() {
        Optional<ConfigItemValueType> optional = ConfigItemValueType.get(getValueType());
        // unknown value type, default return string value
        if (!optional.isPresent()) {
            return getStrValue();
        }

        Object value = null;
        switch (optional.get()) {
            case INT: {
                value = getIntValue();
                break;
            }
            case STRING:
            case ADDRESS:
            case ADDRESS_LIST:
            case PASSWORD: {
                value = getStrValue();
                break;
            }
            case BOOL: {
                value = isBoolValue();
                break;
            }
            default: {
                break;
            }
        }

        return value;
    }
}
