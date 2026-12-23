package com.example.labequipmentbookingsystem.controller;

import com.example.labequipmentbookingsystem.common.PageResult;
import com.example.labequipmentbookingsystem.common.Result;
import com.example.labequipmentbookingsystem.dto.StatusRequest;
import com.example.labequipmentbookingsystem.dto.UserCreateRequest;
import com.example.labequipmentbookingsystem.dto.UserQuery;
import com.example.labequipmentbookingsystem.dto.UserUpdateRequest;
import com.example.labequipmentbookingsystem.security.UserContext;
import com.example.labequipmentbookingsystem.service.UserService;
import com.example.labequipmentbookingsystem.vo.UserVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class UserAdminController {

    private final UserService userService;

    @GetMapping
    public Result<PageResult<UserVO>> page(UserQuery query) {
        return Result.ok(userService.page(query));
    }

    @PostMapping
    public Result<UserVO> create(@Valid @RequestBody UserCreateRequest request) {
        return Result.ok("用户创建成功", userService.create(request));
    }

    @PutMapping("/{id}")
    public Result<UserVO> update(@PathVariable Long id, @Valid @RequestBody UserUpdateRequest request) {
        return Result.ok("用户信息已更新", userService.update(id, request, UserContext.require()));
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest request) {
        userService.updateStatus(id, request.status(), UserContext.require());
        return Result.ok();
    }

    @PutMapping("/{id}/reset-password")
    public Result<Void> resetPassword(@PathVariable Long id) {
        userService.resetPassword(id);
        return Result.ok("密码已重置为 123456", null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        userService.delete(id, UserContext.require());
        return Result.ok();
    }
}
