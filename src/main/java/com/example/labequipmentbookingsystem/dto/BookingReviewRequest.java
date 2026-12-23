package com.example.labequipmentbookingsystem.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BookingReviewRequest(
        @NotNull(message = "请选择审批结果") Boolean approved,

        @Size(max = 255, message = "审批意见不能超过255个字符")
        String comment) {
}
