package com.pxil.entities.sec;

import java.util.UUID;

import com.pxil.config.audit.AuditableEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * AppRole
 *
 * System Role for Authorization
 *
 * Purpose:
 * - Represents a role used in the system for RBAC.
 * - Roles are never directly assigned to users; roles are linked via groups.
 *
 * Structure:
 * AppUser → AppUserGroup → AppGroup → AppGroupRole → AppRole
 *
 * Details:
 * - id: Primary key (UUID)
 * - roleName: Unique role name used for authorization
 *
 * Relationships:
 * - Referenced by AppGroupRole via its role field (Many-to-One from AppGroupRole side)
 *
 * Notes:
 * - Roles must have unique names (enforced by role_name unique constraint)
 * - Active role-group mappings are determined via activeC flag in AppGroupRole
 *
 * Author: Sanjeev Kumar
 * Date  : 13-Dec-2025
 * Version: 1.0
 */

@Entity
@Table(name = "app_roles")
@Getter
@Setter
public class AppRole extends AuditableEntity {

	/** Primary key (UUID) */
	@Id
	@Column(name = "id", nullable = false)
	private UUID id;

	/** Unique role name for authorization */
	@Column(name = "role_name", nullable = false, unique = true, length = 50)
	private String roleName;

}
