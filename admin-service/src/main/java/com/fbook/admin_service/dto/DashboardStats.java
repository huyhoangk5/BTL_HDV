package com.fbook.admin_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DashboardStats {
    private Long totalBooks;
    private Long totalOrders;
    private Long totalUsers;
    private Double monthlyRevenue;
    private Integer revenueChangePercent;
}
