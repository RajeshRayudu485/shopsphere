package com.shopsphere_auth_service.servicImpl;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shopsphere_auth_service.entity.RefreshToken;
import com.shopsphere_auth_service.repository.RefreshTokenRepository;
import com.shopsphere_auth_service.service.RefreshTokenService;

@Service
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private static final Logger log =
            LoggerFactory.getLogger(RefreshTokenServiceImpl.class);

    private final RefreshTokenRepository refreshTokenRepository;

    public RefreshTokenServiceImpl(
            RefreshTokenRepository refreshTokenRepository) {

        this.refreshTokenRepository = refreshTokenRepository;

        log.info("RefreshTokenServiceImpl initialized");
    }

    // ==========================================
    // Create Refresh Token
    // ==========================================

    @Override
    public RefreshToken createRefreshToken(Long userId) {

        log.info("Creating refresh token. userId={}", userId);

        RefreshToken refreshToken = new RefreshToken();

        refreshToken.setUserId(userId);

        refreshToken.setToken(
                UUID.randomUUID().toString()
        );

        refreshToken.setExpiryDate(
                Instant.now().plus(30, ChronoUnit.DAYS)
        );

        RefreshToken savedToken =
                refreshTokenRepository.save(refreshToken);

        log.info(
                "Refresh token saved successfully. userId={}, expiryDate={}",
                userId,
                savedToken.getExpiryDate()
        );

        return savedToken;
    }

    // ==========================================
    // Find Refresh Token
    // ==========================================

    @Override
    public Optional<RefreshToken> findByToken(String token) {

        log.info("Searching for refresh token in database");

        Optional<RefreshToken> refreshToken =
                refreshTokenRepository.findByToken(token);

        if (refreshToken.isPresent()) {

            log.info(
                    "Refresh token found. userId={}",
                    refreshToken.get().getUserId()
            );

        } else {

            log.warn(
                    "Refresh token not found in database"
            );
        }

        return refreshToken;
    }

    // ==========================================
    // Check Expiration
    // ==========================================

    @Override
    public boolean isExpired(RefreshToken refreshToken) {

        boolean expired =
                refreshToken.getExpiryDate()
                        .isBefore(Instant.now());

        if (expired) {

            log.warn(
                    "Refresh token expired. userId={}, expiryDate={}",
                    refreshToken.getUserId(),
                    refreshToken.getExpiryDate()
            );

        } else {

            log.info(
                    "Refresh token is valid. userId={}, expiryDate={}",
                    refreshToken.getUserId(),
                    refreshToken.getExpiryDate()
            );
        }

        return expired;
    }

    // ==========================================
    // Delete Refresh Token
    // ==========================================

    @Override
    @Transactional
    public void deleteByToken(String token) {

        log.info("Deleting refresh token");

        refreshTokenRepository.deleteByToken(token);

        log.info("Refresh token deleted successfully");
    }

    // ==========================================
    // Delete All User Tokens
    // ==========================================

    @Override
    @Transactional
    public void deleteByUserId(Long userId) {

        log.info(
                "Deleting all refresh tokens. userId={}",
                userId
        );

        refreshTokenRepository.deleteByUserId(userId);

        log.info(
                "All refresh tokens deleted successfully. userId={}",
                userId
        );
    }
}