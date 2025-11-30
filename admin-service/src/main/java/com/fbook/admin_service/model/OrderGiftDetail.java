package com.fbook.admin_service.model;

import lombok.*;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "order_gift_detail")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderGiftDetail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="order_gift_detailid")
    private Long id;

    @Column(precision=12, scale=2)
    private BigDecimal price;

    private Integer quantity;

    @Column(precision=12, scale=2)
    private BigDecimal subtotal;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="book_id")
    private Book book;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="order_giftid")
    private OrderGift orderGift;
}
