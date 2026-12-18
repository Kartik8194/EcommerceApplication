package com.ecommerce.ecommerce_backend.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RefreshSessionResult {

    private String accessToken;
    private String tokenType;
    private long expiresIn;
    private String refreshToken;
}
