package com.example.labequipmentbookingsystem.service;

import com.example.labequipmentbookingsystem.common.BusinessException;
import com.example.labequipmentbookingsystem.common.Constants;
import com.example.labequipmentbookingsystem.dto.BookingReviewRequest;
import com.example.labequipmentbookingsystem.entity.Booking;
import com.example.labequipmentbookingsystem.entity.User;
import com.example.labequipmentbookingsystem.mapper.BookingMapper;
import com.example.labequipmentbookingsystem.mapper.UserMapper;
import com.example.labequipmentbookingsystem.security.CurrentUser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ApprovalServiceTest {

    @Mock
    private BookingMapper bookingMapper;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private ApprovalService approvalService;

    private Booking pendingBooking(Long id, Long userId) {
        Booking booking = new Booking();
        booking.setId(id);
        booking.setUserId(userId);
        booking.setStatus(Constants.BOOKING_PENDING);
        return booking;
    }

    private User user(Long id, String role) {
        User user = new User();
        user.setId(id);
        user.setRole(role);
        return user;
    }

    @Test
    void teacherCanApproveStudentBooking() {
        when(bookingMapper.selectById(1L)).thenReturn(pendingBooking(1L, 4L));
        when(userMapper.selectById(4L)).thenReturn(user(4L, Constants.ROLE_STUDENT));
        when(bookingMapper.review(eq(1L), eq(Constants.BOOKING_PENDING), eq(Constants.BOOKING_APPROVED),
                eq("同意"), eq(2L), any(LocalDateTime.class))).thenReturn(1);

        CurrentUser teacher = new CurrentUser(2L, "teacher", "张明远", Constants.ROLE_TEACHER);
        approvalService.review(1L, new BookingReviewRequest(true, " "), teacher);

        verify(bookingMapper).review(eq(1L), eq(Constants.BOOKING_PENDING), eq(Constants.BOOKING_APPROVED),
                eq("同意"), eq(2L), any(LocalDateTime.class));
    }

    @Test
    void teacherCannotApproveTeacherBooking() {
        when(bookingMapper.selectById(2L)).thenReturn(pendingBooking(2L, 3L));
        when(userMapper.selectById(3L)).thenReturn(user(3L, Constants.ROLE_TEACHER));

        CurrentUser teacher = new CurrentUser(2L, "teacher", "张明远", Constants.ROLE_TEACHER);
        BusinessException exception = assertThrows(BusinessException.class,
                () -> approvalService.review(2L, new BookingReviewRequest(true, "同意"), teacher));

        assertEquals(403, exception.getCode());
        verify(bookingMapper, never()).review(anyLong(), anyString(), anyString(), anyString(), anyLong(), any());
    }

    @Test
    void rejectWithoutCommentIsRejected() {
        when(bookingMapper.selectById(3L)).thenReturn(pendingBooking(3L, 4L));
        when(userMapper.selectById(4L)).thenReturn(user(4L, Constants.ROLE_STUDENT));

        CurrentUser teacher = new CurrentUser(2L, "teacher", "张明远", Constants.ROLE_TEACHER);
        BusinessException exception = assertThrows(BusinessException.class,
                () -> approvalService.review(3L, new BookingReviewRequest(false, "  "), teacher));

        assertEquals(400, exception.getCode());
        verify(bookingMapper, never()).review(anyLong(), anyString(), anyString(), anyString(), anyLong(), any());
    }

    @Test
    void cannotApproveOwnBooking() {
        when(bookingMapper.selectById(4L)).thenReturn(pendingBooking(4L, 2L));

        CurrentUser teacher = new CurrentUser(2L, "teacher", "张明远", Constants.ROLE_TEACHER);
        BusinessException exception = assertThrows(BusinessException.class,
                () -> approvalService.review(4L, new BookingReviewRequest(true, "同意"), teacher));

        assertEquals(403, exception.getCode());
        verify(bookingMapper, never()).review(anyLong(), anyString(), anyString(), anyString(), anyLong(), any());
    }
}
