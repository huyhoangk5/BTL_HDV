package com.fbook.admin_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MonthlyRevenue {
    private String month;      // "2024-11"
    private Double revenue;     // 5000000.0
}
