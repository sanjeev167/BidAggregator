package com.pxil.config.audit;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * CONFIGURATION CLASS: JpaAuditConfig
 *
 * <h2>Purpose</h2>
 * <p>
 * Enables Spring Data JPA Auditing across the entire application.
 * Once activated, audit metadata is automatically populated for all
 * entities that extend {@code AuditableEntity}.
 * </p>
 *
 * <h2>Audit Fields Managed</h2>
 * <ul>
 *   <li>{@code created_by}</li>
 *   <li>{@code created_at}</li>
 *   <li>{@code updated_by}</li>
 *   <li>{@code updated_at}</li>
 * </ul>
 *
 * <h2>Core Components Involved</h2>
 * <ul>
 *   <li>{@link com.pxil.config.audit.AuditorAwareImpl} — resolves current user UUID</li>
 *   <li>{@link org.springframework.data.jpa.domain.support.AuditingEntityListener}</li>
 *   <li>{@code AuditableEntity} — base class for auditable JPA entities</li>
 * </ul>
 *
 * <h2>How It Works</h2>
 * <ol>
 *   <li>Spring detects {@link EnableJpaAuditing} during startup</li>
 *   <li>AuditingEntityListener is registered automatically</li>
 *   <li>
 *     {@link org.springframework.data.domain.AuditorAware} is invoked on:
 *     <ul>
 *       <li>{@code @PrePersist} (INSERT)</li>
 *       <li>{@code @PreUpdate}  (UPDATE)</li>
 *     </ul>
 *   </li>
 * </ol>
 *
 * <h2>Configuration Details</h2>
 * <ul>
 *   <li>
 *     {@code auditorAwareRef = "auditorAware"}<br>
 *     References the Spring-managed {@code AuditorAware<UUID>} bean
 *     used to resolve the current authenticated user.
 *   </li>
 * </ul>
 *
 * <h2>Security Dependency</h2>
 * <ul>
 *   <li>Spring Security must populate {@code SecurityContextHolder}</li>
 *   <li>{@code JwtAuthFilter} is responsible for setting {@code AppUser} as principal</li>
 * </ul>
 *
 * <h2>Design Notes</h2>
 * <ul>
 *   <li>No audit logic exists in service or repository layers</li>
 *   <li>Unauthenticated or system executions may result in NULL audit values</li>
 *   <li>This behavior is intentional and prevents forced impersonation</li>
 * </ul>
 *
 * <h2>Thread Safety</h2>
 * <ul>
 *   <li>Configuration-only class</li>
 *   <li>Stateless and safe for concurrent access</li>
 * </ul>
 *
 * Author : Sanjeev Kumar  
 * Date   : 13-Dec-2025  
 * Scope  : JPA auditing enablement
 */

@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorAware")
public class JpaAuditConfig {
    // Enables JPA auditing infrastructure; no implementation logic required
}
