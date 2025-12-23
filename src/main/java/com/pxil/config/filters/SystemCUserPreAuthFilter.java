package com.pxil.config.filters;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.UUID;

import org.slf4j.MDC;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * ================================================================================================
 * SystemCUserPreAuthFilter
 * ================================================================================================
 *
 * PURPOSE:
 * --------
 * This filter runs *before* Spring Security’s Basic Authentication inside the
 * `/api/system/**` security chain.
 *
 * It prepares MDC values so Logback can generate structured dynamic log folders
 * for system-to-system calls. Since system users authenticate using **Basic Auth**
 * (and not JWT), the username must be manually extracted from the Authorization header.
 *
 * Values populated in MDC:
 * - traceId        → unique per request
 * - ipAddress      → client IP (X-Forwarded-For supported)
 
 * - day            → log folder date (dd-MM-yyyy)
 * - dynamicLogPath → Base folder for Logback routing
 *
 * WHY NEEDED:
 * -----------
 * - System calls create logs even *before* authentication.
 * - To avoid `unknown/` folders, this filter extracts username from Basic Auth
 *   and constructs the correct `dynamicLogPath` *before* Spring Security's BasicAuthenticationFilter runs.
 *
 * REQUEST FLOW:
 * -------------
 *   ┌───────────────────────────────────────────────────────────┐
 *   │ Incoming request to /api/system/**                        │
 *   └───────────────────────────────────────────────────────────┘
 *                  │
 *                  ▼
 *   SystemCUserPreAuthFilter    <-- (this filter)
 *     - Extracts Basic Auth username
 *     - Generates traceId, resolves IP/session
 *     - Populates MDC keys including dynamicLogPath
 *                  │
 *                  ▼
 *   BasicAuthenticationFilter   (Spring Security)
 *                  │
 *                  ▼
 *   Controller / Service layer
 *
 * IMPORTANT:
 * ----------
 * - `MDC.clear()` is executed in the finally block to prevent leakage in thread pools.
 * - `sanitizePath()` ensures safe folder names for Windows & Linux filesystems.
 *
 * Used By:
 * --------
 * - logback-spring.xml via the key `%X{dynamicLogPath}`
 *
 * Author: Sanjeev Kumar
 * @since 22-12-2025
 * ================================================================================================
 */
public class SystemCUserPreAuthFilter extends OncePerRequestFilter {
	
	
	
	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
	    String path = request.getServletPath();
	    boolean skip = !path.startsWith("/api/system/");
	    if(skip) {
	        System.out.println("Skipping SystemCUserPreAuthFilter for path: " + path);
	    }
	    return skip;
	}


    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain)
            throws ServletException, IOException {

        try {
            setupSystemUserDynamicLogPathMDC(request);
           // System.out.println("MDC BEFORE chain: " + MDC.getCopyOfContextMap());
            chain.doFilter(request, response);
            //System.out.println("MDC AFTER chain: " + MDC.getCopyOfContextMap());

        } finally {
            // MUST clear MDC to avoid value leakage between threads
            MDC.clear();
        }
    }

    /**
     * Extracts metadata from the request and populates MDC:
     * - traceId
     * - ipAddress
     * - sessionId
     * - day (dd-MM-yyyy)
     * - Basic Auth username (system user)
     * - dynamicLogPath used by Logback
     */
    private void setupSystemUserDynamicLogPathMDC(HttpServletRequest request) {

    	System.out.println("Call received in SystemCUserPreAuthFilter at => " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS")));
        // --- Basic metadata ----------------------------------------------------
        String day = sanitizePath(LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
        String ip = sanitizePath(resolveClientIp(request));
       
        String traceId = UUID.randomUUID().toString();

        MDC.put("traceId", traceId);
        MDC.put("ipAddress", ip);
       
        MDC.put("day", day);

        // --- Extract System Username from Basic Auth --------------------------
        String username = "UNKNOWN";

        try {
            String authHeader = request.getHeader("Authorization");

            if (authHeader != null && authHeader.startsWith("Basic ")) {

                // Base64 decode → "username:password"
                String base64Credentials = authHeader.substring(6);
                byte[] decodedBytes = Base64.getDecoder().decode(base64Credentials);
                String decoded = new String(decodedBytes, StandardCharsets.UTF_8);

                // Extract only username
                String[] parts = decoded.split(":", 2);
                if (parts.length > 0) {
                    username = sanitizePath(parts[0]);
                }
            }
        } catch (Exception ignore) {
            // Fallback username remains "UNKNOWN"
        }

        // --- Final dynamic path for System User logging -----------------------
        MDC.put("dynamicLogPath",
                day + "/System_Users/" + ip + "/" + username );
    }

    /**
     * Resolves real client IP. If behind proxy/load balancer, uses X-Forwarded-For.
     */
    private String resolveClientIp(HttpServletRequest request) {
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            return xff.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    /**
     * Returns existing servlet session ID, otherwise "-".
     */
    private String resolveSessionId(HttpServletRequest request) {
        return request.getSession(false) != null
                ? request.getSession(false).getId()
                : "-";
    }

    /**
     * Makes string safe for file paths by replacing illegal characters.
     */
    private String sanitizePath(String input) {
        if (input == null || input.isBlank()) {
            return "unknown";
        }
        return input.replaceAll("[\\\\/:*?\"<>|]", "_");
    }
}
