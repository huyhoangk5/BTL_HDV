package com.mycompany.authservice.domain;

import jakarta.persistence.*;
import lombok.Data;

import java.time.Instant;
import java.io.Serializable;
@Data
@Entity
@Table(name = "refresh_token")
public class RefreshToken implements Serializable {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String token;

    @Column(name = "expiry_date", nullable = false)
    private Instant expiryDate;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User user;


}
