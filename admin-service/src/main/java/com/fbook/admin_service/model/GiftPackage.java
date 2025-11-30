package com.fbook.admin_service.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "gift_package")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GiftPackage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long giftPackageid;

    @Column(nullable = false)
    private String packageName;

    @Column(precision = 10, scale = 2)
    private BigDecimal packageFee;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String paperType;
    private String giftBox;
    private String greetingCard;
    private String imageurl;
}