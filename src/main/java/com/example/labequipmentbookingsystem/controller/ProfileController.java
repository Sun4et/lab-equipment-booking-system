package com.example.labequipmentbookingsystem.controller;

import com.example.labequipmentbookingsystem.common.Result;
import com.example.labequipmentbookingsystem.dto.PasswordChangeRequest;
import com.example.labequipmentbookingsystem.dto.ProfileUpdateRequest;
import com.example.labequipmentbookingsystem.security.UserContext;
import com.example.labequipmentbookingsystem.service.UserService;
import com.example.labequipmentbookingsystem.vo.UserVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final UserService userService;

    @GetMapping
    public Result<UserVO> profile() {
        return Result.ok(userService.getProfile(UserContext.require().id()));
    }

    @PutMapping
    public Result<UserVO> updateProfile(@Valid @RequestBody ProfileUpdateRequest request) {
        return Result.ok("个人信息已更新", userService.updateProfile(UserContext.require().id(), request));
    }

    @PutMapping("/password")
    public Result<Void> changePassword(@Valid @RequestBody PasswordChangeRequest request) {
        userService.changePassword(UserContext.require().id(), request);
        return Result.ok("密码修改成功，请重新登录", null);
    }
}
