package com.fbook.admin_service.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "order_gift")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderGift {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long orderGiftid;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "gift_packageid")
    private GiftPackage giftPackage;

    private String recipientName;
    private String recipientPhone;
    private String recipientAddress;

    @Column(columnDefinition = "TEXT")
    private String message;

    private String deliveryMethod;
    private LocalDateTime deliveryDate;

    @Column(precision = 10, scale = 2)
    private BigDecimal shippingFee;

    @Column(precision = 10, scale = 2)
    private BigDecimal giftWrapFee;

    @Column(precision = 12, scale = 2)
    private BigDecimal totalAmount;

    private String status;
    private String paymentMethod;
    private String transactionid;
    private LocalDateTime createAt;
    private LocalDateTime paidAt;
}