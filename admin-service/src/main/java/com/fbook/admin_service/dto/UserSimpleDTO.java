package com.fbook.admin_service.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserSimpleDTO {
    private Long userId;
    private String userName;
    private String email;
    private String fullName;
    private String phone;
    private String address;
}
