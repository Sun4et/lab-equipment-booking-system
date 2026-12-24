package com.example.labequipmentbookingsystem.controller;

import com.example.labequipmentbookingsystem.common.PageResult;
import com.example.labequipmentbookingsystem.common.Result;
import com.example.labequipmentbookingsystem.dto.BookingCreateRequest;
import com.example.labequipmentbookingsystem.dto.BookingQuery;
import com.example.labequipmentbookingsystem.security.CurrentUser;
import com.example.labequipmentbookingsystem.security.UserContext;
import com.example.labequipmentbookingsystem.service.BookingService;
import com.example.labequipmentbookingsystem.vo.BookingVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    public Result<BookingVO> create(@Valid @RequestBody BookingCreateRequest request) {
        CurrentUser user = UserContext.require();
        return Result.ok("预约提交成功", bookingService.create(user.id(), user.role(), request));
    }

    @GetMapping("/my")
    public Result<PageResult<BookingVO>> myBookings(BookingQuery query) {
        return Result.ok(bookingService.myBookings(UserContext.require().id(), query));
    }

    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        bookingService.cancel(id, UserContext.require().id());
        return Result.ok("预约已取消", null);
    }

    @PutMapping("/{id}/return")
    public Result<Void> returnEquipment(@PathVariable Long id) {
        bookingService.returnEquipment(id, UserContext.require().id());
        return Result.ok("设备已归还", null);
    }
}
