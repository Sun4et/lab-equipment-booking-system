package com.example.labequipmentbookingsystem.service;

import com.example.labequipmentbookingsystem.common.BusinessException;
import com.example.labequipmentbookingsystem.common.Constants;
import com.example.labequipmentbookingsystem.common.PageResult;
import com.example.labequipmentbookingsystem.common.TextUtils;
import com.example.labequipmentbookingsystem.dto.PasswordChangeRequest;
import com.example.labequipmentbookingsystem.dto.ProfileUpdateRequest;
import com.example.labequipmentbookingsystem.dto.UserCreateRequest;
import com.example.labequipmentbookingsystem.dto.UserQuery;
import com.example.labequipmentbookingsystem.dto.UserUpdateRequest;
import com.example.labequipmentbookingsystem.entity.User;
import com.example.labequipmentbookingsystem.mapper.AnnouncementMapper;
import com.example.labequipmentbookingsystem.mapper.BookingMapper;
import com.example.labequipmentbookingsystem.mapper.UserMapper;
import com.example.labequipmentbookingsystem.security.CurrentUser;
import com.example.labequipmentbookingsystem.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final BookingMapper bookingMapper;
    private final AnnouncementMapper announcementMapper;
    private final PasswordEncoder passwordEncoder;

    public PageResult<UserVO> page(UserQuery query) {
        query.normalize();
        long total = userMapper.countByQuery(query);
        List<UserVO> records = total == 0
                ? List.of()
                : userMapper.selectByQuery(query).stream().map(UserVO::from).toList();
        return PageResult.of(total, records);
    }

    @Transactional
    public UserVO create(UserCreateRequest request) {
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
        user.setRole(request.role());
        user.setStatus(request.status());
        try {
            userMapper.insert(user);
        } catch (DuplicateKeyException e) {
            throw new BusinessException("用户名或学号/工号已被他人使用");
        }
        return UserVO.from(userMapper.selectById(user.getId()));
    }

    @Transactional
    public UserVO update(Long id, UserUpdateRequest request, CurrentUser operator) {
        User user = requireUser(id);
        if (user.getId().equals(operator.id())
                && (request.status() != 1 || !Constants.ROLE_ADMIN.equals(request.role()))) {
            throw new BusinessException("不能禁用或降级当前登录的管理员账号");
        }
        user.setRealName(request.realName().trim());
        user.setUserNo(TextUtils.trimToNull(request.userNo()));
        user.setDepartment(TextUtils.trimToNull(request.department()));
        user.setPhone(TextUtils.trimToNull(request.phone()));
        user.setEmail(TextUtils.trimToNull(request.email()));
        user.setRole(request.role());
        user.setStatus(request.status());
        try {
            userMapper.update(user);
        } catch (DuplicateKeyException e) {
            throw new BusinessException("学号/工号已被其他用户使用");
        }
        return UserVO.from(userMapper.selectById(id));
    }

    @Transactional
    public void updateStatus(Long id, Integer status, CurrentUser operator) {
        User user = requireUser(id);
        if (user.getId().equals(operator.id()) && status == 0) {
            throw new BusinessException("不能禁用当前登录的管理员账号");
        }
        userMapper.updateStatus(id, status);
    }

    @Transactional
    public void delete(Long id, CurrentUser operator) {
        if (id.equals(operator.id())) {
            throw new BusinessException("不能删除当前登录的账号");
        }
        requireUser(id);
        if (bookingMapper.countByUserId(id) > 0 || announcementMapper.countByPublisher(id) > 0) {
            throw new BusinessException("该用户存在预约或公告数据，无法删除，请改为禁用账号");
        }
        userMapper.deleteById(id);
    }

    @Transactional
    public void resetPassword(Long id) {
        requireUser(id);
        userMapper.updatePassword(id, passwordEncoder.encode("123456"));
    }

    public UserVO getProfile(Long userId) {
        return UserVO.from(requireUser(userId));
    }

    @Transactional
    public UserVO updateProfile(Long userId, ProfileUpdateRequest request) {
        User user = requireUser(userId);
        user.setRealName(request.realName().trim());
        user.setUserNo(TextUtils.trimToNull(request.userNo()));
        user.setDepartment(TextUtils.trimToNull(request.department()));
        user.setPhone(TextUtils.trimToNull(request.phone()));
        user.setEmail(TextUtils.trimToNull(request.email()));
        try {
            userMapper.updateProfile(user);
        } catch (DuplicateKeyException e) {
            throw new BusinessException("学号/工号已被其他用户使用");
        }
        return UserVO.from(userMapper.selectById(userId));
    }

    @Transactional
    public void changePassword(Long userId, PasswordChangeRequest request) {
        User user = requireUser(userId);
        if (!passwordEncoder.matches(request.oldPassword(), user.getPassword())) {
            throw new BusinessException("原密码不正确");
        }
        if (request.oldPassword().equals(request.newPassword())) {
            throw new BusinessException("新密码不能与原密码相同");
        }
        userMapper.updatePassword(userId, passwordEncoder.encode(request.newPassword()));
    }

    private User requireUser(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        return user;
    }
}
