package com.pxil.dtos.sec;

import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

/**
 * UserTokenDto
 *
 * Data Transfer Object for the UserToken entity.
 *
 * Purpose:
 * - Encapsulate token information for a user.
 * - Facilitate creation, retrieval, and management of access and refresh tokens.
 *
 * Fields:
 * - id: Optional UUID of the token record
 * - userId: UUID of the AppUser owning the token
 * - accessToken: Optional JWT access token for audit or invalidation
 * - refreshToken: Hashed refresh token
 * - issuedAt: Timestamp when the token was issued
 * - expiresAt: Token expiration timestamp
 * - revoked: Indicates whether the token has been manually revoked
 *
 * Author: Sanjeev Kumar
 * Date  : 2025-12-13
 */

@Getter
@Setter
public class UserTokenDto {

    private UUID id;
    private UUID userId;
    private String accessToken;
    private String refreshToken;
    private OffsetDateTime issuedAt;
    private OffsetDateTime expiresAt;
    private boolean revoked = false;
}
