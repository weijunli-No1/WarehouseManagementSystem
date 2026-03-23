package com.warehouse.controller;

import com.warehouse.common.result.Result;
import com.warehouse.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/summary")
    public Result<?> summary() {
        return Result.success(dashboardService.summary());
    }

    @GetMapping("/trend")
    public Result<?> trend() {
        return Result.success(dashboardService.trend());
    }

    @GetMapping("/inventory-top")
    public Result<?> inventoryTop() {
        return Result.success(dashboardService.inventoryTop());
    }
}
