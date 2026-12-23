package com.example.labequipmentbookingsystem.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "请输入用户名")
        @Pattern(regexp = "^[A-Za-z0-9_]{4,20}$", message = "用户名需为4-20位字母、数字或下划线")
        String username,

        @NotBlank(message = "请输入密码")
        @Size(min = 6, max = 20, message = "密码长度需为6-20位")
        String password,

        @NotBlank(message = "请输入姓名")
        @Size(max = 50, message = "姓名不能超过50个字符")
        String realName,

        @Size(max = 30, message = "学号不能超过30个字符")
        String userNo,

        @Size(max = 80, message = "院系不能超过80个字符")
        String department,

        @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "手机号格式不正确")
        String phone,

        @Email(message = "邮箱格式不正确")
        @Size(max = 80, message = "邮箱不能超过80个字符")
        String email) {
}
