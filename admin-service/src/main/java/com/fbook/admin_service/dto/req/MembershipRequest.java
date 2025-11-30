package com.fbook.admin_service.dto.req;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MembershipRequest {
    private Long userId;
    private String membershipType; // SILVER, GOLD, PLATINUM
    private Integer months; // Số tháng
    private String bankType; // Tên ngân hàng
}
