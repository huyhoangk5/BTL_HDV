package com.fbook.admin_service.dto.res;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserMembershipResponse {
    private Long userId;
    private String userName;
    private String email;
    private String fullName;
    private String phone;

    // Membership info (nếu có)
    private Long membershipId;
    private String membershipType;
    private BigDecimal discountPercent;
    private String status;
    private LocalDateTime expiresAt;
}

