package com.example.labequipmentbookingsystem.vo;

import java.util.List;

public record AdminStatsVO(
        long userCount,
        long teacherCount,
        long studentCount,
        long equipmentCount,
        long totalStock,
        long labCount,
        long categoryCount,
        long bookingCount,
        long pendingBookingCount,
        long todayBookingCount,
        List<ChartItem> statusDistribution,
        List<ChartItem> categoryDistribution,
        List<ChartItem> bookingTrend,
        List<BookingVO> recentBookings) {
}
