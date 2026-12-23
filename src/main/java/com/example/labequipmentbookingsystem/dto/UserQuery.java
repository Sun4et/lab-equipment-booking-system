package com.example.labequipmentbookingsystem.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class UserQuery extends PageQuery {
    private String role;
    private Integer status;

    @Override
    public void normalize() {
        super.normalize();
        if (role != null) {
            role = role.trim().toUpperCase();
            if (role.isEmpty() || "ALL".equals(role)) {
                role = null;
            }
        }
    }
}
