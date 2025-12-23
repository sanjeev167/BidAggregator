package com.pxil.entities.sec;

import java.time.OffsetDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * UserToken
 *
 * JWT Token Storage
 *
 * Purpose:
 * - Stores access and refresh tokens for JWT-based authentication
 * - Each token is linked to a specific AppUser
 * - Supports token revocation, validation, and lifetime tracking
 * - Enables auditing and secure token management
 *
 * Database Table:
 * - Table name: user_tokens
 *
 * Fields:
 * - id: Primary key, UUID, auto-generated
 * - user: Associated AppUser (Many-to-One, LAZY fetch)
 * - accessToken: Optional JWT used for authentication and audit
 * - refreshToken: Hashed refresh token for renewing access tokens
 * - issuedAt / expiresAt: Lifetime of the token
 * - revoked: Indicates manual revocation (true = revoked)
 * - createdAt / updatedAt: Auditing timestamps automatically managed via entity callbacks
 *
 * Audit Handling:
 * - On first persist: sets both createdAt and updatedAt to current time
 * - On update: updates updatedAt automatically
 *
 * Notes:
 * - Access tokens may be null in some cases (system users or pre-issued tokens)
 * - Refresh tokens must be stored securely (hashed) to prevent compromise
 * - Revocation flag can be used by JWT filter/service to invalidate tokens
 *
 * Author: Sanjeev Kumar
 * Date  : 13-Dec-2025
 * Version: 1.0
 */

@Entity
@Table(name = "user_tokens")
@Getter
@Setter
public class UserToken {

	/** Primary key (UUID) */
	@Id
	@Column(name = "id", nullable = false)
	private UUID id;

	/** Optional JWT access token */
	@Column(name = "access_token")
	private String accessToken;

	/** Hashed refresh token */
	@Column(name = "refresh_token", nullable = false)
	private String refreshToken;

	/** Token issued timestamp */
	@Column(name = "issued_at", nullable = false)
	private OffsetDateTime issuedAt;

	/** Token expiry timestamp */
	@Column(name = "expires_at", nullable = false)
	private OffsetDateTime expiresAt;

	/** Flag to mark token as revoked */
	@Column(name = "revoked", nullable = false)
	private boolean revoked = false;

	/** Audit field: creation timestamp */
	@Column(name = "created_at", nullable = false, updatable = false)
	private OffsetDateTime createdAt;

	/** Audit field: last updated timestamp */
	@Column(name = "updated_at", nullable = false)
	private OffsetDateTime updatedAt;

	/** User associated with this token */
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private AppUser user;

	/**
	 * Automatically sets createdAt and updatedAt before first persist.
	 */
	@PrePersist
	protected void onCreate() {
		OffsetDateTime now = OffsetDateTime.now();
		createdAt = now;
		updatedAt = now;
	}

	/**
	 * Automatically updates updatedAt before each update.
	 */
	@PreUpdate
	protected void onUpdate() {
		updatedAt = OffsetDateTime.now();
	}
}
