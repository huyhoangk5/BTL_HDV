package com.fbook.admin_service.dto.res;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

// DTO cho Response - Danh sách Order Gift (Summary)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderGiftListResponse {
    private Long orderGiftId;

    // User info
    private Long userId;
    private String userName;
    private String userEmail;
    private String userFullName;

    // Gift Package info
    private Long giftPackageId;
    private String giftPackageName;
    private BigDecimal giftPackageFee;

    // Recipient info
    private String recipientName;
    private String recipientPhone;
    private String recipientAddress;

    // Order info
    private BigDecimal totalAmount;
    private String status;
    private String paymentMethod;
    private String deliveryMethod;
    private LocalDateTime deliveryDate;
    private LocalDateTime createdAt;
    private LocalDateTime paidAt;
}
