package com.example.labequipmentbookingsystem.service;

import com.example.labequipmentbookingsystem.common.Constants;
import com.example.labequipmentbookingsystem.mapper.BookingMapper;
import com.example.labequipmentbookingsystem.mapper.StatsMapper;
import com.example.labequipmentbookingsystem.security.CurrentUser;
import com.example.labequipmentbookingsystem.vo.AdminStatsVO;
import com.example.labequipmentbookingsystem.vo.BookingVO;
import com.example.labequipmentbookingsystem.vo.ChartItem;
import com.example.labequipmentbookingsystem.vo.DashboardStatsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StatsService {

    private static final int TREND_DAYS = 7;

    private final StatsMapper statsMapper;
    private final BookingMapper bookingMapper;

    public AdminStatsVO adminOverview() {
        LocalDate startDate = LocalDate.now().minusDays(TREND_DAYS - 1);
        List<ChartItem> trend = fillTrend(statsMapper.countBookingTrend(startDate), startDate);
        List<BookingVO> recentBookings = bookingMapper.selectRecent(5);
        return new AdminStatsVO(
                statsMapper.countUsers(),
                statsMapper.countUsersByRole(Constants.ROLE_TEACHER),
                statsMapper.countUsersByRole(Constants.ROLE_STUDENT),
                statsMapper.countEquipment(),
                statsMapper.sumTotalStock(),
                statsMapper.countLabs(),
                statsMapper.countCategories(),
                statsMapper.countBookings(),
                statsMapper.countPendingBookings(),
                statsMapper.countTodayBookings(),
                statsMapper.countBookingsByStatus(),
                statsMapper.countEquipmentByCategory(),
                trend,
                recentBookings
        );
    }

    public DashboardStatsVO dashboard(CurrentUser user) {
        String role = user.role();
        long pendingApprovalCount;
        if (Constants.ROLE_TEACHER.equals(role)) {
            pendingApprovalCount = bookingMapper.countPendingByOwnerRole(Constants.ROLE_STUDENT);
        } else if (Constants.ROLE_ADMIN.equals(role)) {
            pendingApprovalCount = bookingMapper.countPending();
        } else {
            pendingApprovalCount = 0;
        }
        long userCount = Constants.ROLE_ADMIN.equals(role) ? statsMapper.countUsers() : 0;
        return new DashboardStatsVO(
                role,
                statsMapper.countEquipment(),
                statsMapper.countAvailableEquipment(),
                statsMapper.countLabs(),
                bookingMapper.countByUser(user.id()),
                bookingMapper.countByUserAndStatus(user.id(), Constants.BOOKING_PENDING),
                bookingMapper.countByUserAndStatus(user.id(), Constants.BOOKING_APPROVED),
                bookingMapper.countByUserAndStatus(user.id(), Constants.BOOKING_COMPLETED),
                bookingMapper.countByUserAndStatus(user.id(), Constants.BOOKING_REJECTED),
                bookingMapper.countByUserAndStatus(user.id(), Constants.BOOKING_CANCELLED),
                pendingApprovalCount,
                statsMapper.countPublishedAnnouncements(),
                userCount
        );
    }

    private List<ChartItem> fillTrend(List<ChartItem> raw, LocalDate startDate) {
        Map<String, Long> rawMap = new HashMap<>();
        if (raw != null) {
            for (ChartItem item : raw) {
                rawMap.put(item.getName(), item.getValue());
            }
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        List<ChartItem> result = new ArrayList<>(TREND_DAYS);
        for (int i = 0; i < TREND_DAYS; i++) {
            String key = startDate.plusDays(i).format(formatter);
            result.add(new ChartItem(key, rawMap.getOrDefault(key, 0L)));
        }
        return result;
    }
}
