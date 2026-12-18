
package com.ecommerce.ecommerce_backend.auth.controller;

import com.ecommerce.ecommerce_backend.auth.dto.LoginRequest;
import com.ecommerce.ecommerce_backend.auth.dto.LoginResponse;
import com.ecommerce.ecommerce_backend.auth.dto.LoginSessionResult;
import com.ecommerce.ecommerce_backend.auth.dto.RefreshSessionResult;
import com.ecommerce.ecommerce_backend.auth.service.AuthService;
import com.ecommerce.ecommerce_backend.common.exception.BusinessException;
import com.ecommerce.ecommerce_backend.common.response.ApiResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // LOGIN API
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest request) {

        // Get access token and refresh token
        LoginSessionResult result = authService.login(request);

        // Create HttpOnly refresh-token cookie
        ResponseCookie refreshCookie = ResponseCookie
                .from("refreshToken", result.getRefreshToken())
                .httpOnly(true)
                .secure(false) // Local HTTP development only
                .sameSite("Strict")
                .path("/api/v1/auth")
                .maxAge(Duration.ofDays(7))
                .build();

        // Return access token in JSON and refresh token in cookie
        return ResponseEntity.ok()
                .header(
                        HttpHeaders.SET_COOKIE,
                        refreshCookie.toString()
                )
                .body(
                        ApiResponse.success(
                                "Login Successful",
                                result.getLoginResponse()
                        )
                );
    }

    // REFRESH TOKEN API
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<LoginResponse>> refreshToken(
            @CookieValue(
                    name = "refreshToken",
                    required = false
            ) String refreshToken
    ) {

        if (refreshToken == null || refreshToken.isBlank()) {
            throw new BusinessException(
                    "Refresh token is missing"
            );
        }

        RefreshSessionResult result =
                authService.refreshAccessToken(refreshToken);

        // Replace old refresh-token cookie
        ResponseCookie refreshCookie = ResponseCookie
                .from("refreshToken", result.getRefreshToken())
                .httpOnly(true)
                .secure(false) // Local HTTP development only
                .sameSite("Strict")
                .path("/api/v1/auth")
                .maxAge(Duration.ofDays(7))
                .build();

        LoginResponse response = new LoginResponse(
                result.getAccessToken(),
                result.getTokenType(),
                result.getExpiresIn()
        );

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.SET_COOKIE,
                        refreshCookie.toString()
                )
                .body(
                        ApiResponse.success(
                                "Access token refreshed successfully",
                                response
                        )
                );
    }


    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @CookieValue(
                    name = "refreshToken",
                    required = false
            ) String refreshToken
    ) {

        // 1. Revoke refresh token in database
        authService.revokeRefreshToken(refreshToken);

        // 2. Create an expired cookie with the same name and path
        ResponseCookie clearCookie = ResponseCookie
                .from("refreshToken", "")
                .httpOnly(true)
                .secure(false) // Local HTTP development only
                .sameSite("Strict")
                .path("/api/v1/auth")
                .maxAge(Duration.ZERO)
                .build();

        // 3. Return response and remove cookie from browser
        return ResponseEntity.ok()
                .header(
                        HttpHeaders.SET_COOKIE,
                        clearCookie.toString()
                )
                .body(
                        ApiResponse.success(
                                "Logout successful",
                                null
                        )
                );
    }

}
