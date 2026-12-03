/*
 * Copyright (c) Zekun 2022-2024. All rights reserved.
 */

package com.zekun.common.etcd;

import java.util.Optional;

/**
 * define etcd config item value type
 *
 * @since 2023-11-15
 */
public enum ConfigItemValueType {
    /**
     * int
     */
    INT(0),
    /**
     * string
     */
    STRING(1),
    /**
     * string with address format
     */
    ADDRESS(2),
    /**
     * comma-separated string with address format
     */
    ADDRESS_LIST(3),
    /**
     * encrypted password string
     */
    PASSWORD(4),
    /**
     * boolean
     */
    BOOL(5);

    /**
     * type value
     */
    private int value;

    ConfigItemValueType(int value) {
        this.value = value;
    }

    /**
     * get value type by type value
     *
     * @param value type value
     * @return value type
     */
    public static Optional<ConfigItemValueType> get(int value) {
        for (ConfigItemValueType type : ConfigItemValueType.values()) {
            if (type.value == value) {
                return Optional.of(type);
            }
        }

        return Optional.empty();
    }
}
