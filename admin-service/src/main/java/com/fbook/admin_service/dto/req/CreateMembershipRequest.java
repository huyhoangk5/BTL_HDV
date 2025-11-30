package com.fbook.admin_service.dto.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateMembershipRequest {
    private Long userId;
    private String membershipType; // BASIC, PREMIUM, VIP
    private BigDecimal discountPercent;
    private Integer months;
    private BigDecimal totalAmount;
    private String bankType;
}
