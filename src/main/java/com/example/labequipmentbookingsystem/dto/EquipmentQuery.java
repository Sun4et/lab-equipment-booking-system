package com.example.labequipmentbookingsystem.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class EquipmentQuery extends PageQuery {
    private Long categoryId;
    private Long labId;
    private String status;

    @Override
    public void normalize() {
        super.normalize();
        if (status != null) {
            status = status.trim().toUpperCase();
            if (status.isEmpty() || "ALL".equals(status)) {
                status = null;
            }
        }
    }
}
