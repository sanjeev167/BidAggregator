package com.pxil.config.audit;

import java.util.Optional;
import java.util.UUID;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.pxil.entities.sec.AppUser;

/**
 * CONFIGURATION CLASS: AuditConfig
 *
 * <h2>Purpose</h2>
 * <p>
 * Configures Spring Data JPA auditing by supplying the current authenticated
 * user's UUID to the persistence layer.
 * </p>
 *
 * <h2>How It Works</h2>
 * <ul>
 *   <li>Spring Data JPA invokes {@link AuditorAware#getCurrentAuditor()} automatically</li>
 *   <li>The auditor value is injected into entities extending {@code AuditableEntity}</li>
 *   <li>Populates {@code created_by} and {@code updated_by} columns transparently</li>
 * </ul>
 *
 * <h2>Security Integration</h2>
 * <ul>
 *   <li>Reads authentication from {@link SecurityContextHolder}</li>
 *   <li>Expects {@link Authentication#getPrincipal()} to be of type {@link AppUser}</li>
 *   <li>Uses {@link UUID} as the canonical user identifier</li>
 * </ul>
 *
 * <h2>Failure & Fallback Behavior</h2>
 * <ul>
 *   <li>If no authentication exists → auditing fields remain NULL</li>
 *   <li>If principal is not {@code AppUser} → auditing is skipped safely</li>
 *   <li>No exceptions are thrown for unauthenticated system actions</li>
 * </ul>
 *
 * <h2>Design Notes</h2>
 * <ul>
 *   <li>Stateless and thread-safe</li>
 *   <li>Relies entirely on Spring Security context</li>
 *   <li>Must be enabled via {@code @EnableJpaAuditing}</li>
 * </ul>
 *
 * Author  : Sanjeev Kumar  
 * Since   : 14-Dec-2025  
 * Scope   : JPA auditing integration
 */

@Configuration
public class AuditConfig {

    /**
     * Supplies the current authenticated user's UUID for JPA auditing.
     *
     * <p>
     * This bean is consumed automatically by Spring Data JPA and is responsible for
     * populating:
     * </p>
     * <ul>
     *   <li>{@code created_by} on entity creation</li>
     *   <li>{@code updated_by} on entity updates</li>
     * </ul>
     *
     * <p>
     * The value is resolved from {@link SecurityContextHolder} and extracted
     * from the authenticated {@link AppUser} principal.
     * </p>
     *
     * @return {@link AuditorAware} providing the current user's UUID, or empty if unavailable
     */
    @Bean
    public AuditorAware<UUID> auditorAware() {
        return () -> {

            // Retrieve authentication from Spring Security context
            Authentication authentication = SecurityContextHolder
                    .getContext()
                    .getAuthentication();

            // No authentication or unauthenticated request
            if (authentication == null || !authentication.isAuthenticated()) {
                return Optional.empty();
            }

            // Extract principal from authentication
            Object principal = authentication.getPrincipal();

            // Only AppUser principals are supported for auditing
            if (principal instanceof AppUser user) {
                return Optional.of(user.getId()); // UUID of authenticated user
            }

            // Unsupported principal type (e.g., anonymous, system process)
            return Optional.empty();
        };
    }
}
