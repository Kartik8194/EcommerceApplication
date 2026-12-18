
package com.ecommerce.ecommerce_backend.auth.service;

import com.ecommerce.ecommerce_backend.auth.dto.LoginRequest;
import com.ecommerce.ecommerce_backend.auth.dto.LoginResponse;
import com.ecommerce.ecommerce_backend.auth.dto.LoginSessionResult;
import com.ecommerce.ecommerce_backend.auth.dto.RefreshSessionResult;
import com.ecommerce.ecommerce_backend.auth.dto.RotatedRefreshToken;
import com.ecommerce.ecommerce_backend.auth.security.JwtService;
import com.ecommerce.ecommerce_backend.common.exception.ResourceNotFoundException;
import com.ecommerce.ecommerce_backend.user.entity.User;
import com.ecommerce.ecommerce_backend.user.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager manager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final UserDetailsService userDetailsService;
    private final UserRepository userRepository;
    private final long accessTokenExpirationMs;

    public AuthServiceImpl(
            AuthenticationManager manager,
            JwtService jwtService,
            RefreshTokenService refreshTokenService,
            UserDetailsService userDetailsService,
            UserRepository userRepository,
            @Value("${jwt.access-token-expiration-ms}")
            long accessTokenExpirationMs
    ) {
        this.manager = manager;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.userDetailsService = userDetailsService;
        this.userRepository = userRepository;
        this.accessTokenExpirationMs = accessTokenExpirationMs;
    }

    @Override
    public LoginSessionResult login(LoginRequest request) {

        String email = request.getEmail().trim().toLowerCase();

        // 1. Authenticate user credentials
        Authentication authentication = manager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        email,
                        request.getPassword()
                )
        );

        UserDetails userDetails =
                (UserDetails) authentication.getPrincipal();

        // 2. Retrieve actual application User entity
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")
                );

        // 3. Generate access JWT
        String accessToken =
                jwtService.generateAccessToken(userDetails);

        // 4. Generate and store refresh token hash
        String refreshToken =
                refreshTokenService.createRefreshToken(user);

        // 5. Prepare existing login response
        LoginResponse loginResponse = new LoginResponse(
                accessToken,
                "Bearer",
                accessTokenExpirationMs / 1000
        );

        // 6. Return both tokens internally
        return new LoginSessionResult(
                loginResponse,
                refreshToken
        );
    }

    @Override
    public RefreshSessionResult refreshAccessToken(String refreshToken) {

        RotatedRefreshToken result =
                refreshTokenService.rotateRefreshToken(refreshToken);

        UserDetails userDetails =
                userDetailsService.loadUserByUsername(
                        result.getUser().getEmail()
                );

        String accessToken =
                jwtService.generateAccessToken(userDetails);

        return new RefreshSessionResult(
                accessToken,
                "Bearer",
                accessTokenExpirationMs / 1000,
                result.getRawRefreshToken()
        );
    }

    @Override
    public void revokeRefreshToken(String refreshToken) {
        refreshTokenService.revokeRefreshToken(refreshToken);
    }
}
