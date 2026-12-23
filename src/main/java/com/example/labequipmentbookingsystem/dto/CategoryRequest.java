package com.example.labequipmentbookingsystem.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
        @NotBlank(message = "请输入分类名称")
        @Size(max = 50, message = "分类名称不能超过50个字符")
        String name,

        @Size(max = 255, message = "分类描述不能超过255个字符")
        String description,

        @Min(value = 0, message = "排序号不能小于0")
        Integer sortOrder) {
}
