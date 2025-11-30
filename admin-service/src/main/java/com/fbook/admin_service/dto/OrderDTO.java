package com.fbook.admin_service.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDTO {
    private Long orderId;
    private String userName;
    private String userFullName;
    private LocalDateTime orderDate;
    private String status;
    private BigDecimal totalAmount;
}

