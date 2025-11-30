package com.fbook.admin_service.dto.res;

import com.fbook.admin_service.dto.GiftPackageSimpleDTO;
import com.fbook.admin_service.dto.OrderGiftItemDTO;
import com.fbook.admin_service.dto.UserSimpleDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderGiftDetailResponse {
    private Long orderGiftId;

    // User info
    private UserSimpleDTO user;

    // Gift Package info
    private GiftPackageSimpleDTO giftPackage;

    // Order details (list of books)
    private List<OrderGiftItemDTO> orderDetails;

    // Recipient info
    private String recipientName;
    private String recipientPhone;
    private String recipientAddress;
    private String message;

    // Delivery info
    private String deliveryMethod;
    private LocalDateTime deliveryDate;

    // Payment info
    private BigDecimal shippingFee;
    private BigDecimal giftWrapFee;
    private BigDecimal totalAmount;
    private String status;
    private String paymentMethod;
    private String transactionId;

    // Timestamps
    private LocalDateTime createdAt;
    private LocalDateTime paidAt;
}