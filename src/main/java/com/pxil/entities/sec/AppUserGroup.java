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
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

/**
 * AppUserGroup
 *
 * User ↔ Group Mapping
 *
 * Purpose:
 * - Represents the association between users and groups for Role-Based Access Control (RBAC)
 * - Allows each user to belong to multiple groups and each group to include multiple users
 * - Replaces implicit @ManyToMany mappings to support audit logging and soft-delete
 *
 * Structure:
 * AppUser → AppUserGroup → AppGroup → AppGroupRole → AppRole
 *
 * Database Table:
 * - Table name: app_user_groups
 * - Unique constraint on combination of app_user_id and app_group_id
 *
 * Audit and Deletion Strategy:
 * - Inherits audit fields (createdBy, createdAt, updatedBy, updatedAt, activeC) from AuditableEntity
 * - Soft-delete handled by setting activeC = 'N' instead of physical deletion
 * - Hard delete cascades only if associated AppUser or AppGroup is deleted
 *
 * Relationships:
 * - user: Many-to-One mapping to AppUser
 * - group: Many-to-One mapping to AppGroup
 *
 * Notes:
 * - Only active user-group mappings should be considered when calculating effective roles
 * - Fetch type is lazy to avoid unnecessary loading of associated users or groups
 *
 * Author: Sanjeev Kumar
 * Date  : 13-Dec-2025
 * Version: 1.0
 */

@Entity
@Table(name = "app_user_groups", uniqueConstraints = {
		@UniqueConstraint(columnNames = { "app_user_id", "app_group_id" }) })
@Getter
@Setter
public class AppUserGroup extends AuditableEntity {

	/** Primary key (UUID) */
	@Id
	@Column(name = "id", nullable = false)
	private UUID id;

	/** User assigned to the group */
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "app_user_id", nullable = false)
	private AppUser user;

	/** Group to which the user belongs */
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "app_group_id", nullable = false)
	private AppGroup group;
}
