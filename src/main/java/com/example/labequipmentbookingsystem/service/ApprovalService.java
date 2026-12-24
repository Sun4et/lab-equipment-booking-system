package com.example.labequipmentbookingsystem.service;

import com.example.labequipmentbookingsystem.common.BusinessException;
import com.example.labequipmentbookingsystem.common.Constants;
import com.example.labequipmentbookingsystem.common.PageResult;
import com.example.labequipmentbookingsystem.common.TextUtils;
import com.example.labequipmentbookingsystem.dto.BookingQuery;
import com.example.labequipmentbookingsystem.dto.BookingReviewRequest;
import com.example.labequipmentbookingsystem.entity.Booking;
import com.example.labequipmentbookingsystem.entity.User;
import com.example.labequipmentbookingsystem.mapper.BookingMapper;
import com.example.labequipmentbookingsystem.mapper.UserMapper;
import com.example.labequipmentbookingsystem.security.CurrentUser;
import com.example.labequipmentbookingsystem.vo.BookingVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ApprovalService {

    private final BookingMapper bookingMapper;
    private final UserMapper userMapper;

    /**
     * 审批列表：教师只能看到学生提交的预约，管理员可以看到全部预约。
     */
    public PageResult<BookingVO> page(BookingQuery query, CurrentUser currentUser) {
        if (Constants.ROLE_TEACHER.equals(currentUser.role())) {
            query.setOwnerRole(Constants.ROLE_STUDENT);
        }
        query.normalize();
        long total = bookingMapper.countVOByQuery(query);
        List<BookingVO> records = total == 0 ? List.of() : bookingMapper.selectVOByQuery(query);
        return PageResult.of(total, records);
    }

    /**
     * 审批预约：
     * 学生预约可由教师或管理员审批；教师预约只能由管理员审批；任何人不能审批自己的预约。
     */
    @Transactional
    public void review(Long id, BookingReviewRequest request, CurrentUser currentUser) {
        Booking booking = bookingMapper.selectById(id);
        if (booking == null) {
            throw new BusinessException(404, "预约记录不存在");
        }
        if (!Constants.BOOKING_PENDING.equals(booking.getStatus())) {
            throw new BusinessException("该预约已处理，请刷新后重试");
        }
        if (booking.getUserId().equals(currentUser.id())) {
            throw new BusinessException(403, "不能审批自己提交的预约");
        }
        User owner = userMapper.selectById(booking.getUserId());
        if (owner == null) {
            throw new BusinessException(404, "预约用户不存在");
        }
        if (Constants.ROLE_TEACHER.equals(currentUser.role())
                && !Constants.ROLE_STUDENT.equals(owner.getRole())) {
            throw new BusinessException(403, "教师只能审批学生提交的预约");
        }

        String newStatus;
        String comment = TextUtils.trimToNull(request.comment());
        if (Boolean.TRUE.equals(request.approved())) {
            newStatus = Constants.BOOKING_APPROVED;
            if (comment == null) {
                comment = "同意";
            }
        } else {
            if (comment == null) {
                throw new BusinessException("驳回预约时请填写审批意见");
            }
            newStatus = Constants.BOOKING_REJECTED;
        }

        int rows = bookingMapper.review(id, Constants.BOOKING_PENDING, newStatus, comment,
                currentUser.id(), LocalDateTime.now());
        if (rows == 0) {
            throw new BusinessException(409, "预约状态已发生变化，请刷新后重试");
        }
    }
}
