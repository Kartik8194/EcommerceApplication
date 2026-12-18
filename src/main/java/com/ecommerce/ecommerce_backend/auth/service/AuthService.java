package com.ecommerce.ecommerce_backend.auth.service;

import com.ecommerce.ecommerce_backend.auth.dto.LoginRequest;
import com.ecommerce.ecommerce_backend.auth.dto.LoginResponse;
import com.ecommerce.ecommerce_backend.auth.dto.LoginSessionResult;
import com.ecommerce.ecommerce_backend.auth.dto.RefreshSessionResult;

public interface AuthService {

    public LoginSessionResult login(LoginRequest request);
    RefreshSessionResult refreshAccessToken(String refreshToken);
    void revokeRefreshToken(String refreshToken);
}
