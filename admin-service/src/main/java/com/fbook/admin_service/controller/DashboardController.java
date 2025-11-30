package com.fbook.admin_service.controller;

import com.fbook.admin_service.dto.DashboardStats;
import com.fbook.admin_service.dto.MonthlyRevenue;
import com.fbook.admin_service.dto.OrderStatusCount;
import com.fbook.admin_service.model.Order;
import com.fbook.admin_service.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/dashboard")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * API: Lấy thống kê tổng quan
     * GET /admin/dashboard/stats
     */
    @GetMapping("/stats")
    public ResponseEntity<DashboardStats> getDashboardStats() {
        return ResponseEntity.ok(dashboardService.getDashboardStats());
    }

    /**
     * API: Lấy doanh thu theo tháng (cho biểu đồ line chart)
     * GET /admin/dashboard/revenue/monthly
     */
    @GetMapping("/revenue/monthly")
    public ResponseEntity<List<MonthlyRevenue>> getMonthlyRevenue() {
        return ResponseEntity.ok(dashboardService.getMonthlyRevenue());
    }

    /**
     * API: Đếm đơn hàng theo trạng thái (cho biểu đồ pie chart)
     * GET /admin/dashboard/orders/status-count
     */
    @GetMapping("/orders/status-count")
    public ResponseEntity<List<OrderStatusCount>> getOrderStatusCount() {
        return ResponseEntity.ok(dashboardService.getOrderStatusCount());
    }


}
