package com.example.MemberShipServiceV2.Entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "membership")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class Membership {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "membership_type")
    private String membershipType;

    @Column(name = "months")
    private int months;

    @Column(name = "bank_type")
    private String bankType;

    @Column(name = "discount_percent")
    private double discountPercent;

    @Column(name = "total_amount")
    private double totalAmount;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Column(name = "status")
    private String status;

    @ManyToOne
    @JoinColumn(name = "user_id", referencedColumnName = "user_id")
    private User user;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.expiresAt = LocalDateTime.now().plusMonths(this.months);
        this.status = "ACTIVE";
    }
}
