package com.fbook.admin_service.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MembershipDTO {
    private Long id;

    // Thông tin user
    private Long userId;
    private String userName;
    private String userFullName;
    private String userEmail;

    // Thông tin membership
    private String membershipType;
    private BigDecimal discountPercent;
    private String status;
    private Integer months;
    private BigDecimal totalAmount;
    private String bankType;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
}
