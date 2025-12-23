package com.pxil.services.sec;

import java.util.List;
import java.util.UUID;

import com.pxil.dtos.sec.UserTokenDto;

/**
 * Service: UserTokenService
 *
 * Author : Sanjeev Kumar
 * Date   : 2025-12-13
 *
 * Provides business operations for the UserToken entity.
 *
 * Responsibilities:
 * - Create, update, revoke, and delete tokens
 * - Retrieve tokens by user or by refresh token
 * - Support token lifecycle management and validation
 */

public interface UserTokenService {

    UserTokenDto createToken(UserTokenDto dto);

    UserTokenDto updateToken(UUID id, UserTokenDto dto);

    UserTokenDto getTokenById(UUID id);

    List<UserTokenDto> getTokensByUserId(UUID userId);

    UserTokenDto getTokenByRefreshToken(String refreshToken);

    void deleteToken(UUID id);

    void revokeToken(UUID id);
}
