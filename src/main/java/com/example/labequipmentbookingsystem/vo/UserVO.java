package com.example.labequipmentbookingsystem.vo;

import com.example.labequipmentbookingsystem.entity.User;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public record UserVO(
        Long id,
        String username,
        String realName,
        String userNo,
        String department,
        String phone,
        String email,
        String role,
        Integer status,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime createTime) {

    public static UserVO from(User user) {
        return new UserVO(
                user.getId(),
                user.getUsername(),
                user.getRealName(),
                user.getUserNo(),
                user.getDepartment(),
                user.getPhone(),
                user.getEmail(),
                user.getRole(),
                user.getStatus(),
                user.getCreateTime()
        );
    }
}
