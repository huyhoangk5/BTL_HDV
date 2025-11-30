package com.fbook.admin_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserMembershipDTO {
    // Thông tin user
    private Long userId;
    private String userName;
    private String fullName;
    private String email;
    private String phone;

    // Thông tin membership
    private Long membershipId;
    private String membershipType;
    private String status;
    private BigDecimal discountPercent;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
}
