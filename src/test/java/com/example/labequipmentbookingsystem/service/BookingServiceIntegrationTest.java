package com.example.labequipmentbookingsystem.service;

import com.example.labequipmentbookingsystem.common.BusinessException;
import com.example.labequipmentbookingsystem.common.Constants;
import com.example.labequipmentbookingsystem.dto.BookingCreateRequest;
import com.example.labequipmentbookingsystem.vo.BookingVO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 基于真实 MySQL 的预约服务集成测试，测试结束后事务回滚，不污染演示数据。
 */
@SpringBootTest
@Transactional
class BookingServiceIntegrationTest {

    @Autowired
    private BookingService bookingService;

    @Test
    void createBookingShouldReserveStockAndRejectOverflow() {
        LocalDateTime start = LocalDateTime.of(2099, 1, 1, 9, 0);
        LocalDateTime end = LocalDateTime.of(2099, 1, 1, 11, 0);

        BookingVO booking = bookingService.create(4L, Constants.ROLE_STUDENT,
                new BookingCreateRequest(1L, 2, start, end, "JUnit 集成测试：正常预约"));

        assertThat(booking.getStatus()).isEqualTo(Constants.BOOKING_PENDING);
        assertThat(booking.getBookingNo()).startsWith("BK");
        assertThat(booking.getEquipmentName()).isEqualTo("数字示波器");

        // 设备1总库存12台，本时段已预约2台，剩余10台；再预约11台应失败
        assertThatThrownBy(() -> bookingService.create(5L, Constants.ROLE_STUDENT,
                new BookingCreateRequest(1L, 11, start, end, "JUnit 集成测试：超量预约")))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("余量不足");
    }

    @Test
    void cancelPendingBookingShouldReleaseStock() {
        LocalDateTime start = LocalDateTime.of(2099, 2, 1, 14, 0);
        LocalDateTime end = LocalDateTime.of(2099, 2, 1, 16, 0);

        BookingVO booking = bookingService.create(4L, Constants.ROLE_STUDENT,
                new BookingCreateRequest(2L, 20, start, end, "JUnit 集成测试：占满库存"));
        assertThat(booking.getQuantity()).isEqualTo(20);

        bookingService.cancel(booking.getId(), 4L);

        BookingVO again = bookingService.create(5L, Constants.ROLE_STUDENT,
                new BookingCreateRequest(2L, 20, start, end, "JUnit 集成测试：取消后释放库存"));
        assertThat(again.getQuantity()).isEqualTo(20);
    }
}
