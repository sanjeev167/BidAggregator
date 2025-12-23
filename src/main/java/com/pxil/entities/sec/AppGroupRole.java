package com.pxil.entities.sec;

import java.util.UUID;

import com.pxil.config.audit.AuditableEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * AppGroupRole
 *
 * Mapping between AppGroup and AppRole.
 *
 * Purpose:
 * - Represents the assignment of roles to groups for RBAC.
 * - Roles are never assigned directly to users; groups carry roles.
 * - Supports auditing and soft-delete via activeC field from AuditableEntity.
 *
 * Structure:
 * AppUser → AppUserGroup → AppGroup → AppGroupRole → AppRole
 *
 * Fields:
 * - id: Primary key (UUID)
 * - group: Associated AppGroup
 * - role: Associated AppRole
 * - activeC: Soft-delete / active flag ('Y' = active, 'N' = inactive)
 *
 * Relationships:
 * - Many-to-One to AppGroup via app_group_id
 * - Many-to-One to AppRole via app_role_id
 *
 * Notes:
 * - Use isActive() to check whether this mapping is active.
 * - Soft delete is implemented by setting activeC = 'N'; no physical deletion.
 * - Enables traversal from a user to their effective roles via groups.
 *
 * Author: Sanjeev Kumar
 * Date  : 14-Dec-2025
 * Version: 1.0
 */

@Entity
@Table(name = "app_group_roles")
@Getter
@Setter
public class AppGroupRole extends AuditableEntity {

	/** Primary key (UUID) */
	@Id
	@Column(name = "id", nullable = false)
	private UUID id;

	/** Associated AppGroup */
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "app_group_id", nullable = false)
	private AppGroup group;

	/** Associated AppRole */
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "app_role_id", nullable = false)
	private AppRole role;
}
