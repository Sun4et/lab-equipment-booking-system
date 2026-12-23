package com.example.labequipmentbookingsystem.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AnnouncementRequest(
        @NotBlank(message = "请输入公告标题")
        @Size(max = 120, message = "公告标题不能超过120个字符")
        String title,

        @NotBlank(message = "请输入公告内容")
        String content,

        @NotNull(message = "请选择发布状态")
        @Min(value = 0, message = "状态不正确")
        @Max(value = 1, message = "状态不正确")
        Integer status) {
}
