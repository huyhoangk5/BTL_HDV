package com.example.BankService.Entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "banksdiscount")
@Data
public class BankDiscount {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "bank_name") // Mapping với cột trong DB
    private String bankName;

    @Column(name = "discount_percent")
    private Double discountPercent;
}