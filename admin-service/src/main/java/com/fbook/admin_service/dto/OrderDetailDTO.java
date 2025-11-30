package com.fbook.admin_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDetailDTO {
    private Long orderId;

    // Thông tin user
    private String userName;
    private String userFullName;
    private String userEmail;
    private String userPhone;
    private String userAddress;

    // Thông tin đơn hàng
    private LocalDateTime orderDate;
    private String status;
    private BigDecimal totalAmount;

    // Danh sách sản phẩm
    private List<OrderItemDTO> items;
}
