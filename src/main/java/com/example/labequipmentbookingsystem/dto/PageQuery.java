package com.example.labequipmentbookingsystem.dto;

import lombok.Data;

/**
 * 分页查询基类，page 从 1 开始。
 */
@Data
public class PageQuery {

    private Integer page = 1;
    private Integer pageSize = 10;
    private String keyword;

    public int getOffset() {
        normalize();
        return (page - 1) * pageSize;
    }

    public void normalize() {
        if (page == null || page < 1) {
            page = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }
        if (pageSize > 100) {
            pageSize = 100;
        }
        if (keyword != null) {
            keyword = keyword.trim();
            if (keyword.isEmpty()) {
                keyword = null;
            }
        }
    }
}
