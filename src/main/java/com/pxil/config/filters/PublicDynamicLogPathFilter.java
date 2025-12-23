package com.pxil.config.filters;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

import org.slf4j.MDC;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * =================================================================================================
 * PublicDynamicLogPathFilter
 * =================================================================================================
 *
 * PURPOSE: -------- This filter initializes MDC logging values for **public /
 * unauthenticated** endpoints before the request reaches the controller layer.
 *
 * It is registered in the **public SecurityFilterChain** (for paths such as:
 * /auth/** /health/** /swagger/** /v3/api-docs/**
 *
 * Since these endpoints do not require authentication, we cannot derive
 * username, token ID, session details, or user context.
 *
 * Instead, this filter assigns a simplified MDC context containing: - traceId
 * (unique request identifier) - ipAddress (client IP or forwarded IP) - day
 * (dd-MM-yyyy) - dynamicLogPath (folder routing for logback)
 *
 * This allows ALL public log entries to be cleanly separated in Logback like:
 *
 * logs/ └── 25-12-2025/ └── publicCalls/ └── 192.168.1.15/ └── system.log
 *
 * WHEN IT RUNS: ------------- This is a *OncePerRequestFilter*, so it executes
 * exactly once for every incoming public request, BEFORE controllers, services,
 * exception handlers, or Spring Security filters for that chain.
 *
 * LIFECYCLE: ---------- ┌───────────────────────────┐ │ Incoming public request
 * │ └───────────────────────────┘ │ ▼ PublicDynamicLogPathFilter (this filter)
 * - Create traceId - Resolve IP - Set day pattern - Build MDC dynamic log
 * folder │ ▼ Public SecurityFilterChain (permitAll) │ ▼ Controllers
 *
 * CLEANUP: -------- MDC.clear() is executed in a finally block to prevent log
 * contamination between concurrent threads in a thread pool
 * (Tomcat/Jetty/Undertow).
 *
 * PART OF: -------- - BidAggregator logging architecture (DNK Layout /
 * BidAggregator rules) - Works with logback-spring.xml where
 * `%X{dynamicLogPath}` is used for rolling file routing per request category.
 *
 * =================================================================================================
 */

public class PublicDynamicLogPathFilter extends OncePerRequestFilter {

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		String path = request.getServletPath();
		boolean skip = !(path.startsWith("/auth/") || path.startsWith("/health/") || path.startsWith("/swagger/")
				|| path.startsWith("/v3/api-docs/"));
		if (skip) {
			System.out.println("Skipping PublicDynamicLogPathFilter for path: " + path);
		}
		return skip;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		// System.out.println("Call received in PublicDynamicLogPathFilter at => " +
		// LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd
		// HH:mm:ss.SSS")));
		try {
			// ---------------------------------------------------------------------
			// Build date-based folder (dd-MM-yyyy)
			// ---------------------------------------------------------------------
			String day = sanitizePath(LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));

			// ---------------------------------------------------------------------
			// Resolve client IP (direct or proxy)
			// NOTE: For accurate reverse-proxy logs, consider X-Forwarded-For
			// ---------------------------------------------------------------------
			String ip = sanitizePath(resolveClientIp(request));

			// ---------------------------------------------------------------------
			// Create a new traceId per request
			// ---------------------------------------------------------------------
			String traceId = UUID.randomUUID().toString();
			String session = sanitizePath(resolveSessionId(request));

			// ---------------------------------------------------------------------
			// Populate MDC entries for logback routing
			// ---------------------------------------------------------------------
			MDC.put("traceId", traceId);
			MDC.put("ipAddress", ip);
			MDC.put("day", day);

			// Public endpoint → simple dynamic log path
			MDC.put("dynamicLogPath", day + "/publicCalls/" + ip);

			// Continue filter chain
			// System.out.println("MDC BEFORE chain: " + MDC.getCopyOfContextMap());
			chain.doFilter(request, response);
			// System.out.println("MDC AFTER chain: " + MDC.getCopyOfContextMap());

		} finally {
			// Prevent thread-local MDC leakage
			MDC.clear();
		}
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
		return request.getSession(false) != null ? request.getSession(false).getId() : "-";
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
