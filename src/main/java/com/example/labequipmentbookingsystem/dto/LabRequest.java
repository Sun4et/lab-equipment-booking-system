package com.example.labequipmentbookingsystem.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LabRequest(
        @NotBlank(message = "请输入实验室名称")
        @Size(max = 60, message = "实验室名称不能超过60个字符")
        String name,

        @NotBlank(message = "请输入实验室位置")
        @Size(max = 120, message = "实验室位置不能超过120个字符")
        String location,

        @Size(max = 255, message = "实验室简介不能超过255个字符")
        String description,

        @NotNull(message = "请选择实验室状态")
        @Min(value = 0, message = "状态不正确")
        @Max(value = 1, message = "状态不正确")
        Integer status) {
}
