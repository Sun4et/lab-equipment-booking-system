package com.example.labequipmentbookingsystem.controller;

import com.example.labequipmentbookingsystem.common.PageResult;
import com.example.labequipmentbookingsystem.common.Result;
import com.example.labequipmentbookingsystem.dto.BookingQuery;
import com.example.labequipmentbookingsystem.dto.BookingReviewRequest;
import com.example.labequipmentbookingsystem.security.UserContext;
import com.example.labequipmentbookingsystem.service.ApprovalService;
import com.example.labequipmentbookingsystem.vo.BookingVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/approvals")
@RequiredArgsConstructor
public class ApprovalController {

    private final ApprovalService approvalService;

    @GetMapping("/bookings")
    public Result<PageResult<BookingVO>> page(BookingQuery query) {
        return Result.ok(approvalService.page(query, UserContext.require()));
    }

    @PutMapping("/bookings/{id}")
    public Result<Void> review(@PathVariable Long id, @Valid @RequestBody BookingReviewRequest request) {
        approvalService.review(id, request, UserContext.require());
        return Result.ok();
    }
}
