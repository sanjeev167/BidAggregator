package com.pxil.config.audit;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.AuditorAware;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.pxil.entities.sec.AppUser;

/**
 * IMPLEMENTATION CLASS: AuditorAwareImpl
 *
 * <h2>Purpose</h2>
 * <p>
 * Supplies the currently authenticated user's {@link UUID} to Spring Data JPA
 * auditing infrastructure.
 * </p>
 *
 * <h2>Audit Fields Populated</h2>
 * <ul>
 *   <li>{@code created_by} — during entity creation</li>
 *   <li>{@code updated_by} — during entity updates</li>
 * </ul>
 *
 * <h2>Authentication Source</h2>
 * <ul>
 *   <li>Reads authentication from {@link SecurityContextHolder}</li>
 *   <li>Relies on {@link JwtAuthFilter} to set {@link AppUser} as principal</li>
 * </ul>
 *
 * <h2>Security Rules</h2>
 * <ul>
 *   <li>Anonymous users are ignored</li>
 *   <li>Unauthenticated requests produce no auditor</li>
 *   <li>Only {@link AppUser} principals are supported</li>
 * </ul>
 *
 * <h2>Failure Behavior</h2>
 * <ul>
 *   <li>No exceptions are thrown if authentication is missing</li>
 *   <li>Auditing fields remain NULL for system or background processes</li>
 * </ul>
 *
 * <h2>Thread Safety</h2>
 * <ul>
 *   <li>Stateless implementation</li>
 *   <li>Safe for concurrent requests</li>
 * </ul>
 *
 * Author : Sanjeev Kumar  
 * Date   : 14-Dec-2025  
 * Scope  : JPA auditing integration
 */

@Component
public class AuditorAwareImpl implements AuditorAware<UUID> {

    /**
     * Resolves the UUID of the current authenticated user for JPA auditing.
     *
     * <p>
     * This method is invoked automatically by Spring Data JPA when persisting
     * or updating entities that extend {@code AuditableEntity}.
     * </p>
     *
     * @return {@link Optional} containing the authenticated user's UUID,
     *         or {@link Optional#empty()} if authentication is not applicable
     */
    @Override
    public Optional<UUID> getCurrentAuditor() {

        // Obtain authentication from Spring Security context
        Authentication auth = SecurityContextHolder
                .getContext()
                .getAuthentication();

        // Skip auditing for unauthenticated or anonymous requests
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return Optional.empty();
        }

        // Principal is expected to be AppUser (set by JwtAuthFilter)
        Object principal = auth.getPrincipal();

        // Extract UUID from AppUser principal
        if (principal instanceof AppUser user) {
            return Optional.of(user.getId());
        }

        // Unsupported principal type — auditing skipped safely
        return Optional.empty();
    }
}
