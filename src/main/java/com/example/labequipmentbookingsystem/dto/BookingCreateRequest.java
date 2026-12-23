package com.example.labequipmentbookingsystem.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record BookingCreateRequest(
        @NotNull(message = "请选择预约设备") Long equipmentId,

        @NotNull(message = "请输入预约数量")
        @Min(value = 1, message = "预约数量至少为1")
        Integer quantity,

        @NotNull(message = "请选择开始时间")
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime startTime,

        @NotNull(message = "请选择结束时间")
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime endTime,

        @NotBlank(message = "请填写预约用途")
        @Size(max = 255, message = "预约用途不能超过255个字符")
        String purpose) {
}
