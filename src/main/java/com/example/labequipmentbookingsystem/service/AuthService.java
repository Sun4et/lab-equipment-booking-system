package com.example.labequipmentbookingsystem.service;

import com.example.labequipmentbookingsystem.common.BusinessException;
import com.example.labequipmentbookingsystem.common.Constants;
import com.example.labequipmentbookingsystem.common.TextUtils;
import com.example.labequipmentbookingsystem.dto.LoginRequest;
import com.example.labequipmentbookingsystem.dto.RegisterRequest;
import com.example.labequipmentbookingsystem.entity.User;
import com.example.labequipmentbookingsystem.mapper.UserMapper;
import com.example.labequipmentbookingsystem.security.JwtUtil;
import com.example.labequipmentbookingsystem.vo.LoginResponse;
import com.example.labequipmentbookingsystem.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    /**
     * 自助注册只允许创建学生账号，教师与管理员账号由管理员在后台创建。
     */
    @Transactional
    public UserVO register(RegisterRequest request) {
        String username = request.username().trim();
        if (userMapper.selectByUsername(username) != null) {
            throw new BusinessException("用户名已存在，请更换");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRealName(request.realName().trim());
        user.setUserNo(TextUtils.trimToNull(request.userNo()));
        user.setDepartment(TextUtils.trimToNull(request.department()));
        user.setPhone(TextUtils.trimToNull(request.phone()));
        user.setEmail(TextUtils.trimToNull(request.email()));
        user.setRole(Constants.ROLE_STUDENT);
        user.setStatus(1);
        try {
            userMapper.insert(user);
        } catch (DuplicateKeyException e) {
            throw new BusinessException("用户名或学号已被他人使用");
        }
        return UserVO.from(userMapper.selectById(user.getId()));
    }

    public LoginResponse login(LoginRequest request) {
        User user = userMapper.selectByUsername(request.username().trim());
        if (user == null || !passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException(403, "账号已被禁用，请联系管理员");
        }
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        return new LoginResponse(token, UserVO.from(user));
    }

    public UserVO getCurrentUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        return UserVO.from(user);
    }
}
