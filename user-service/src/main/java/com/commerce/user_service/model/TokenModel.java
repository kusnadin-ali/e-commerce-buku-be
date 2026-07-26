package com.commerce.user_service.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "tokens")
@NoArgsConstructor
@AllArgsConstructor
public class TokenModel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column
    private String id;

    @Column
    private String token;

    @Column(name = "refresh_token")
    private String refreshToken;

    @Column(unique = true)
    private String email;

    @Column(name = "exp")
    private LocalDateTime expiration;

    @Column(name = "login_at")
    private LocalDateTime loginAt;
}
