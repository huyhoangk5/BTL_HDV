package com.example.MemberShipServiceV2.Entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder

    public class User {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        @Column(name = "user_id")
        private Long userId;

        @Column(name = "user_name")
        private String userName;

        @Column(name = "password")
        private String password;

        @Column(name = "full_name")
        private String fullName;

        @Column(name = "email")
        private String email;

        @Column(name = "address")
        private String address;

        @Column(name = "phone")
        private String phone;
}