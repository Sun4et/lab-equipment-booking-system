package com.example.labequipmentbookingsystem.controller;

import com.example.labequipmentbookingsystem.common.Result;
import com.example.labequipmentbookingsystem.security.UserContext;
import com.example.labequipmentbookingsystem.service.StatsService;
import com.example.labequipmentbookingsystem.vo.AdminStatsVO;
import com.example.labequipmentbookingsystem.vo.DashboardStatsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class DashboardController {

    private final StatsService statsService;

    @GetMapping("/api/dashboard/stats")
    public Result<DashboardStatsVO> dashboard() {
        return Result.ok(statsService.dashboard(UserContext.require()));
    }

    @GetMapping("/api/admin/stats/overview")
    public Result<AdminStatsVO> adminOverview() {
        return Result.ok(statsService.adminOverview());
    }
}
