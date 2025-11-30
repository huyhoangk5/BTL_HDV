package com.fbook.admin_service.dto.req;

import lombok.*;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GiftPackageRequest {
    private String packageName;
    private BigDecimal packageFee;
    private String description;
    private String paperType;
    private String giftBox;
    private String greetingCard;
    private String imageurl;
}
