package com.fbook.admin_service.dto.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateMembershipRequest {
    private String status; // ACTIVE, EXPIRED, CANCELLED, PENDING
    private LocalDateTime expiresAt;
    private BigDecimal discountPercent;
    private Integer months;
}
