package com.example.labequipmentbookingsystem.common;

import java.util.List;

/**
 * 分页结果。
 */
public record PageResult<T>(long total, List<T> records) {

    public static <T> PageResult<T> of(long total, List<T> records) {
        return new PageResult<>(total, records == null ? List.of() : records);
    }
}
