package com.example.labequipmentbookingsystem.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record EquipmentRequest(
        @NotBlank(message = "请输入设备名称")
        @Size(max = 80, message = "设备名称不能超过80个字符")
        String name,

        @Size(max = 80, message = "设备型号不能超过80个字符")
        String model,

        @NotNull(message = "请选择设备分类")
        Long categoryId,

        @NotNull(message = "请选择所属实验室")
        Long labId,

        @NotNull(message = "请输入设备总数量")
        @Min(value = 1, message = "设备总数量至少为1")
        Integer totalStock,

        @NotBlank(message = "请选择设备状态")
        @Pattern(regexp = "AVAILABLE|MAINTENANCE|DISABLED", message = "设备状态不正确")
        String status,

        @Size(max = 500, message = "设备描述不能超过500个字符")
        String description) {
}
