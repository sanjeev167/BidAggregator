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
 * AppGroup
 *
 * Logical grouping of application users.
 *
 * Purpose:
 * - Represents a group in the application, acting as an intermediate layer between users and roles for RBAC.
 * - Enables assignment of multiple roles to multiple users via linking entities.
 * - Inherits audit fields and soft-delete handling from AuditableEntity.
 *
 * Structure:
 * AppUser → AppUserGroup → AppGroup → AppGroupRole → AppRole
 *
 * Fields:
 * - id: Primary key (UUID supplied by the application)
 * - groupName: Unique group name (max length 50)
 * - userGroups: Users assigned to this group (lazy-loaded via AppUserGroup)
 * - groupRoles: Roles assigned to this group (lazy-loaded via AppGroupRole)
 *
 * Relationships:
 * - One-to-Many to AppUserGroup (inverse side: group field)
 * - One-to-Many to AppGroupRole (inverse side: group field)
 *
 * Notes:
 * - Deactivation should set activeC = 'N' instead of deleting the entity.
 * - All associations go through AppUserGroup and AppGroupRole; no implicit join tables.
 * - Fetch strategy is lazy to avoid unnecessary data loading.
 *
 * Author: Sanjeev Kumar
 * Date  : 14-Dec-2025
 * Version: 1.0
 */

@Entity
@Table(name = "app_groups")
@Getter
@Setter
public class AppGroup extends AuditableEntity {

	/** Primary key (UUID supplied by application) */
	@Id
	@Column(name = "id", nullable = false)
	private UUID id;

	/** Unique name of the group */
	@Column(name = "group_name", nullable = false, length = 50)
	private String groupName;

	/** Users assigned to this group (mapped via AppUserGroup) */
	@OneToMany(mappedBy = "group", fetch = FetchType.LAZY)
	private Set<AppUserGroup> userGroups;

	/** Roles assigned to this group (mapped via AppGroupRole) */
	@OneToMany(mappedBy = "group", fetch = FetchType.LAZY)
	private Set<AppGroupRole> groupRoles;
}
