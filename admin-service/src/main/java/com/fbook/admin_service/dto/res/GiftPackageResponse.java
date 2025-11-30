package com.fbook.admin_service.dto.res;
import lombok.*;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GiftPackageResponse {
    private Long giftPackageid;
    private String packageName;
    private BigDecimal packageFee;
    private String description;
    private String paperType;
    private String giftBox;
    private String greetingCard;
    private String imageurl;
}
