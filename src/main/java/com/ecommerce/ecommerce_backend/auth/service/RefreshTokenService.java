package com.ecommerce.ecommerce_backend.auth.service;

import com.ecommerce.ecommerce_backend.auth.dto.RotatedRefreshToken;
import com.ecommerce.ecommerce_backend.auth.entity.RefreshToken;
import com.ecommerce.ecommerce_backend.auth.repository.RefreshTokenRepository;
import com.ecommerce.ecommerce_backend.user.entity.User;
import com.ecommerce.ecommerce_backend.user.enums.UserStatus;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import com.ecommerce.ecommerce_backend.common.exception.BusinessException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class RefreshTokenService {

    private static final int TOKEN_BYTE_LENGTH = 32;
    private static final long REFRESH_TOKEN_EXPIRY_DAYS = 7;
    private RefreshTokenRepository refreshTokenRepository;
    private final SecureRandom secureRandom;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.secureRandom = new SecureRandom();
    }

    @Transactional
    public String createRefreshToken(User user) {

        // 1. Generate cryptographically secure random bytes
        byte[] randomBytes = new byte[TOKEN_BYTE_LENGTH];

        secureRandom.nextBytes(randomBytes);

        // 2. Convert random bytes into URL-safe token
        String rawToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        // 3. Generate SHA-256 hash
        String tokenHash = hashToken(rawToken);

        // 4. Generate a new token family ID
        String familyId = UUID.randomUUID().toString();

        // 5. Calculate expiration
        Instant expiresAt = Instant.now()
                .plus(REFRESH_TOKEN_EXPIRY_DAYS, ChronoUnit.DAYS);

        // 6. Create RefreshToken entity
        RefreshToken refreshToken = new RefreshToken();

        refreshToken.setUser(user);
        refreshToken.setTokenHash(tokenHash);
        refreshToken.setFamilyId(familyId);
        refreshToken.setExpiresAt(expiresAt);

        // 7. Save token hash in MySQL
        refreshTokenRepository.save(refreshToken);

        // 8. Return original token to caller
        return rawToken;

    }

    private String hashToken(String token) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hashBytes = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hashBytes);

        } catch (NoSuchAlgorithmException exception) {

            throw new IllegalStateException(
                    "SHA-256 algorithm is not available",
                    exception
            );
        }
    }

    @Transactional
    public RotatedRefreshToken rotateRefreshToken(String rawToken) {

        // 1. Hash incoming refresh token
        String tokenHash = hashToken(rawToken);

        // 2. Find token in database
        RefreshToken existingToken =
                refreshTokenRepository.findByTokenHash(tokenHash)
                        .orElseThrow(() ->
                                new BusinessException(
                                        "Invalid refresh token"
                                )
                        );

        // 3. Check whether token was already revoked
        if (existingToken.getRevokedAt() != null) {
            throw new BusinessException(
                    "Refresh token has already been revoked"
            );
        }

        // 4. Check expiration
        if (!existingToken.getExpiresAt().isAfter(Instant.now())) {
            throw new BusinessException(
                    "Refresh token has expired"
            );
        }

        // 5. Check user account status
        if (existingToken.getUser().getStatus() != UserStatus.ACTIVE) {
            throw new BusinessException(
                    "User account is not active"
            );
        }

        // 6. Revoke old refresh token
        existingToken.setRevokedAt(Instant.now());

        refreshTokenRepository.save(existingToken);

        // 7. Generate replacement token
        String newRawToken = generateAndSaveToken(
                existingToken.getUser(),
                existingToken.getFamilyId()
        );

        // 8. Return user and new raw token
        return new RotatedRefreshToken(
                existingToken.getUser(),
                newRawToken
        );
    }

    private String generateAndSaveToken(User user, String familyId) {

        byte[] randomBytes = new byte[TOKEN_BYTE_LENGTH];

        secureRandom.nextBytes(randomBytes);

        String rawToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        String tokenHash = hashToken(rawToken);

        Instant expiresAt = Instant.now()
                .plus(REFRESH_TOKEN_EXPIRY_DAYS, ChronoUnit.DAYS);

        RefreshToken refreshToken = new RefreshToken();

        refreshToken.setUser(user);
        refreshToken.setTokenHash(tokenHash);
        refreshToken.setFamilyId(familyId);
        refreshToken.setExpiresAt(expiresAt);

        refreshTokenRepository.save(refreshToken);

        return rawToken;
    }


    @Transactional
    public void revokeRefreshToken(String rawToken) {

        // 1. Validate incoming token
        if (rawToken == null || rawToken.isBlank()) {
            return;
        }

        // 2. Hash raw token
        String tokenHash = hashToken(rawToken);

        // 3. Find token in database
        RefreshToken existingToken =
                refreshTokenRepository.findByTokenHash(tokenHash)
                        .orElse(null);

        // 4. If token does not exist, nothing to revoke
        if (existingToken == null) {
            return;
        }

        // 5. Avoid revoking an already revoked token again
        if (existingToken.getRevokedAt() != null) {
            return;
        }

        // 6. Revoke refresh token
        existingToken.setRevokedAt(Instant.now());

        // 7. Save updated entity
        refreshTokenRepository.save(existingToken);
    }


}
