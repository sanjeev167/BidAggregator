package com.pxil.entities.sec;

import java.util.Set;
import java.util.UUID;

import com.pxil.config.audit.AuditableEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * AppUser
 *
 * Application User
 *
 * Purpose:
 * - Represents an application user who can authenticate via username/password.
 * - Users are assigned to groups through AppUserGroup mappings.
 * - Serves as the starting point in the RBAC chain:
 *
 * Structure:
 * AppUser → AppUserGroup → AppGroup → AppGroupRole → AppRole
 *
 * Audit Handling:
 * - Inherits createdBy, createdAt, updatedBy, updatedAt, activeC from AuditableEntity
 *
 * Entity Details:
 * - id: Primary key (UUID)
 * - username: Unique login username
 * - passwordHash: Encrypted password
 * - displayName: Optional display name
 * - email: Optional unique email
 * - contactPhone: Optional contact number
 * - enabled: Flag for login eligibility
 * - activeC: Soft-delete flag ('Y' = active, 'N' = inactive)
 * - userGroups: Set of AppUserGroup mappings to fetch associated groups
 *
 * Relationships:
 * - One-to-Many to AppUserGroup (inverse side of `user` field)
 *
 * Notes:
 * - activeC is used to soft-delete users
 * - userGroups allows fetching all groups associated with a user
 * - isActive() and isEnabled() are utility methods for security checks
 *
 * Author: Sanjeev Kumar
 * Date  : 14-Dec-2025
 * Version: 1.0
 */

@Entity
@Table(name = "app_users")
@Getter
@Setter
public class AppUser extends AuditableEntity {

	/** Primary key (UUID) */
	@Id
	@Column(name = "id", nullable = false)
	private UUID id;

	/** Unique username */
	@Column(name = "username", nullable = false, unique = true, length = 255)
	private String username;

	/** Password hash */
	@Column(name = "password_hash", nullable = false, length = 255)
	private String passwordHash;

	/** Display name */
	@Column(name = "display_name", length = 255)
	private String displayName;

	/** Email (optional, unique) */
	@Column(name = "email", unique = true, length = 255)
	private String email;

	/** Contact phone (optional) */
	@Column(name = "contact_phone", length = 50)
	private String contactPhone;

	/** Enabled flag for authentication */
	@Column(name = "enabled", nullable = false)
	private boolean enabled = true;

	/** Active flag for soft delete ('Y' = active, 'N' = inactive) */
	@Column(name = "active_c", nullable = false, length = 1)
	private String activeC = "Y";

	/** Returns true if the user is active ('Y') */
	public boolean isActive() {
		return "Y".equalsIgnoreCase(activeC);
	}

	/** Returns true if the user is enabled for login */
	public boolean isEnabled() {
		return enabled;
	}

	/**
	 * One-to-Many mapping to user groups (AppUserGroup). Allows navigating from a
	 * user to all associated groups.
	 */
	@OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
	private Set<AppUserGroup> userGroups;

	/**
	 * One-to-Many mapping to user groups (AppUserGroup). Allows navigating from a
	 * user to all associated groups.
	 */
	@OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
	private Set<UserToken> userTokens;
}
