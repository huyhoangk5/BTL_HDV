package com.fbook.admin_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderStatusCount {
    private String status;      // "COMPLETED", "PENDING"...
    private Long count;         // Số lượng đơn hàng
}
