package com.pxil.config.audit;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import lombok.Getter;
import lombok.Setter;

/**
 * ABSTRACT BASE CLASS: AuditableEntity
 *
 * <h2>Purpose</h2>
 * <p>
 * Provides a centralized, reusable auditing model for all JPA entities within
 * the BidAggregator platform.
 * </p>
 *
 * <h2>Why This Class Exists</h2>
 * <ul>
 *   <li>Eliminates duplication of audit fields across entities</li>
 *   <li>Enforces a consistent auditing strategy application-wide</li>
 *   <li>Integrates seamlessly with Spring Data JPA Auditing</li>
 * </ul>
 *
 * <h2>Audit Fields Automatically Managed</h2>
 * <ul>
 *   <li><b>created_by</b>  – UUID of user who created the record</li>
 *   <li><b>created_at</b>  – Timestamp of creation</li>
 *   <li><b>updated_by</b>  – UUID of last modifying user</li>
 *   <li><b>updated_at</b>  – Timestamp of last update</li>
 *   <li><b>active_c</b>    – Soft-delete / activation flag (Y/N)</li>
 * </ul>
 *
 * <h2>Auditing Mechanism</h2>
 * <ul>
 *   <li>Relies on {@link org.springframework.data.domain.AuditorAware}</li>
 *   <li>User identity is expected to be provided as a UUID</li>
 *   <li>Automatically populated during persist and update operations</li>
 * </ul>
 *
 * <h2>Design Notes</h2>
 * <ul>
 *   <li>This class is a {@link javax.persistence.MappedSuperclass} and is not a table itself</li>
 *   <li>All entities extending this class inherit audit columns</li>
 *   <li>Uses soft-activation instead of hard deletes</li>
 * </ul>
 *
 * Author : Sanjeev Kumar  
 * Since  : 14-Dec-2025  
 * Scope  : Base auditing model for all JPA entities
 */

@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
public abstract class AuditableEntity {

	/**
	 * UUID of the user who created the entity.
	 * <p>
	 * Value is injected automatically via Spring Data {@code AuditorAware}.
	 * </p>
	 */
	@CreatedBy
	@Column(name = "created_by", updatable = false)
	private UUID createdBy;

	/**
	 * Timestamp indicating when the entity was first created.
	 * <p>
	 * Set automatically during {@code @PrePersist}.
	 * </p>
	 */
	@CreatedDate
	@Column(name = "created_at", updatable = false)
	private LocalDateTime createdAt;

	/**
	 * UUID of the user who last modified the entity.
	 * <p>
	 * Updated automatically on every update operation.
	 * </p>
	 */
	@LastModifiedBy
	@Column(name = "updated_by")
	private UUID updatedBy;

	/**
	 * Timestamp of the most recent modification.
	 */
	@LastModifiedDate
	@Column(name = "updated_at")
	private LocalDateTime updatedAt;

	/**
	 * Soft-activation flag.
	 * <ul>
	 * <li>'Y' → Active</li>
	 * <li>'N' → Inactive / Soft-deleted</li>
	 * </ul>
	 */
	@Column(name = "active_c", nullable = false, length = 1)
	private String activeC = "Y";

	/**
	 * Lifecycle callback executed before the entity is persisted.
	 * <p>
	 * Ensures {@code active_c} is never stored as NULL.
	 * </p>
	 */
	@PrePersist
	protected void onCreate() {
		if (activeC == null) {
			activeC = "Y";
		}
	}

	/**
	 * Convenience helper to check whether the entity is active.
	 *
	 * @return true if {@code active_c = 'Y'}
	 */
	public boolean isActive() {
		return "Y".equalsIgnoreCase(activeC);
	}
}
