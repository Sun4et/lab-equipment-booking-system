package com.example.labequipmentbookingsystem.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class BookingQuery extends PageQuery {
    private String status;
    /**
     * 仅查询某个用户的预约（“我的预约”）。
     */
    private Long userId;
    /**
     * 仅查询某个角色提交的预约（教师审批时只查看学生的预约）。
     */
    private String ownerRole;

    @Override
    public void normalize() {
        super.normalize();
        if (status != null) {
            status = status.trim().toUpperCase();
            if (status.isEmpty() || "ALL".equals(status)) {
                status = null;
            }
        }
        if (ownerRole != null) {
            ownerRole = ownerRole.trim().toUpperCase();
            if (ownerRole.isEmpty() || "ALL".equals(ownerRole)) {
                ownerRole = null;
            }
        }
    }
}
