package com.example.labequipmentbookingsystem.common;

public final class TextUtils {

    private TextUtils() {
    }

    /**
     * 去掉首尾空白，空字符串转 null，便于唯一索引处理。
     */
    public static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
