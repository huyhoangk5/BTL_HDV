package com.fbook.admin_service.model;

import lombok.*;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "membership")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Membership {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    private String membershipType;

    @Column(precision = 5, scale = 2)
    private BigDecimal discountPercent;

    private String status;
    private Integer months;

    @Column(precision = 12, scale = 2)
    private BigDecimal totalAmount;

    private String bankType;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
