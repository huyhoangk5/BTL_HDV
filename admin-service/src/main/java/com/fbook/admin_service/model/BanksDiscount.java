package com.fbook.admin_service.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "banksdiscount")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BanksDiscount {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "bank_name", nullable = false, unique = true)
    private String bankName;

    @Column(name = "discount_percent")
    private Double discountPercent = 0.0;
}
