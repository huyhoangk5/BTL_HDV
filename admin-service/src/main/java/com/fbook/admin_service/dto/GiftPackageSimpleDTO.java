package com.fbook.admin_service.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GiftPackageSimpleDTO {
    private Long giftPackageId;
    private String packageName;
    private BigDecimal packageFee;
    private String description;
    private String paperType;
    private String giftBox;
    private String greetingCard;
    private String imageUrl;
}
