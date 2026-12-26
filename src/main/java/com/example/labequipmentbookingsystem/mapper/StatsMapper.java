package com.example.labequipmentbookingsystem.mapper;

import com.example.labequipmentbookingsystem.vo.ChartItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface StatsMapper {

    long countUsers();

    long countUsersByRole(@Param("role") String role);

    long countEquipment();

    long sumTotalStock();

    long countLabs();

    long countCategories();

    long countBookings();

    long countPendingBookings();

    long countTodayBookings();

    long countAvailableEquipment();

    long countPublishedAnnouncements();

    List<ChartItem> countBookingsByStatus();

    List<ChartItem> countEquipmentByCategory();

    List<ChartItem> countBookingTrend(@Param("startDate") LocalDate startDate);
}
