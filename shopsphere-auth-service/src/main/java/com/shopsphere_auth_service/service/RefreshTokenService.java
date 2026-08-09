package com.shopsphere_auth_service.service;

import java.util.Optional;

import com.shopsphere_auth_service.entity.RefreshToken;

public interface RefreshTokenService {
	RefreshToken createRefreshToken(Long id);

	Optional<RefreshToken> findByToken(String refreshTokenValue);

	boolean isExpired(RefreshToken refreshToken);

	void deleteByToken(String refreshTokenValue);

	void deleteByUserId(Long userId);

}
