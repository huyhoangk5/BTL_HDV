package com.example.MemberShipServiceV2.dto;

import lombok.Data;

@Data
public class MembershipRequest {
    // Thông tin người dùng
    private String userName;
    private String fullName;
    private String phone;
    private String email;
    private String address;

    // Thông tin gói
    private String membershipType;
    private int months;
    private String bankType;
}
