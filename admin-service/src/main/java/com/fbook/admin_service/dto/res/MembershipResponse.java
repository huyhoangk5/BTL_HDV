package com.fbook.admin_service.dto.res;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MembershipResponse {
    private Long id;

    // User info
    private Long userId;
    private String userName;
    private String userEmail;
    private String userFullName;

    // Membership info
    private String membershipType;
    private BigDecimal discountPercent;
    private BigDecimal totalAmount;
    private Integer months;
    private String bankType;
    private String status;

    // Timestamps
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
}
