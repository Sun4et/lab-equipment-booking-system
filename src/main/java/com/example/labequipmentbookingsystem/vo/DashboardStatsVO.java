package com.example.labequipmentbookingsystem.vo;

public record DashboardStatsVO(
        String role,
        long equipmentCount,
        long availableEquipmentCount,
        long labCount,
        long myBookingCount,
        long myPendingCount,
        long myApprovedCount,
        long myCompletedCount,
        long myRejectedCount,
        long myCancelledCount,
        long pendingApprovalCount,
        long publishedAnnouncementCount,
        long userCount) {
}
