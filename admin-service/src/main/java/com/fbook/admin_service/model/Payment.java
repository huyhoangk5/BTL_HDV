package com.fbook.admin_service.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "payment")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long paymentid;

    @ManyToOne
    @JoinColumn(name = "order_id")
    private Order order;

    @ManyToOne
    @JoinColumn(name = "order_giftid")
    private OrderGift orderGift;

    private String paymentMethod;
    private String status;
    private String transactionid;
    private LocalDateTime createAt;
    private LocalDateTime paidAt;
}
