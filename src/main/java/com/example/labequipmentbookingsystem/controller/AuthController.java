package com.example.labequipmentbookingsystem.controller;

import com.example.labequipmentbookingsystem.common.Result;
import com.example.labequipmentbookingsystem.dto.LoginRequest;
import com.example.labequipmentbookingsystem.dto.RegisterRequest;
import com.example.labequipmentbookingsystem.security.UserContext;
import com.example.labequipmentbookingsystem.service.AuthService;
import com.example.labequipmentbookingsystem.vo.LoginResponse;
import com.example.labequipmentbookingsystem.vo.UserVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.ok("登录成功", authService.login(request));
    }

    @PostMapping("/register")
    public Result<UserVO> register(@Valid @RequestBody RegisterRequest request) {
        return Result.ok("注册成功", authService.register(request));
    }

    @GetMapping("/me")
    public Result<UserVO> me() {
        Long userId = UserContext.require().id();
        return Result.ok(authService.getCurrentUser(userId));
    }
}
