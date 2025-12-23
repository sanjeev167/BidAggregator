package com.pxil.config.filters;

import java.io.IOException;
import java.util.Set;

import org.slf4j.MDC;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * SystemCUserFilter
 *
 * <p>
 * Enforces the presence of the X-CUser header for all mutating system API
 * requests.
 * </p>
 *
 * <h3>Purpose</h3>
 * <p>
 * System users (machine/service accounts) do not represent a human user
 * directly. For auditing, compliance, and traceability, every CREATE / UPDATE /
 * DELETE operation must clearly indicate which system user performed the action
 * on behalf of which consumer. The X-CUser header provides this information.
 * </p>
 *
 * <h3>Applied Scope</h3>
 * <ul>
 * <li>URL Scope: /api/system/**</li>
 * <li>HTTP Methods:
 * <ul>
 * <li>POST → CREATE</li>
 * <li>PUT → UPDATE</li>
 * <li>PATCH → UPDATE</li>
 * <li>DELETE → DELETE</li>
 * </ul>
 * </li>
 * </ul>
 *
 * <h3>Not Applied For</h3>
 * <ul>
 * <li>GET requests (read-only)</li>
 * <li>Non-system APIs</li>
 * </ul>
 *
 * <h3>Logging & Auditing</h3>
 * <p>
 * The resolved X-CUser value is placed into the MDC under key
 * <code>cuser</code>, making it automatically available in application logs,
 * audit logs, and distributed tracing systems.
 * </p>
 *
 * <h3>Security Guarantees</h3>
 * <ul>
 * <li>Prevents anonymous system data mutations</li>
 * <li>Forces explicit caller attribution</li>
 * <li>Works only after successful HTTP Basic authentication</li>
 * </ul>
 * <p>
 * <b>Author:</b> Sanjeev Kumar<br>
 * <b>Since:</b> 12-Dec-2025<br>
 * <b>Version:</b> 1.1
 * </p>
 */

@Component
public class SystemCUserFilter extends OncePerRequestFilter {

	/**
	 * HTTP methods that modify server state and therefore REQUIRE the X-CUser
	 * header.
	 */
	private static final Set<String> MUTATING_METHODS = Set.of(HttpMethod.POST.name(), HttpMethod.PUT.name(),
			HttpMethod.PATCH.name(), HttpMethod.DELETE.name());

	/**
	 * Determines whether this filter should be applied.
	 *
	 * <p>
	 * Filter is applied ONLY when:
	 * <ul>
	 * <li>Request path starts with <code>/api/system/</code></li>
	 * <li>HTTP method is POST, PUT, PATCH, or DELETE</li>
	 * </ul>
	 * </p>
	 */
	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {

		// Skip non-system APIs
		if (!request.getRequestURI().startsWith("/api/system/")) {
			return true;
		}

		// Skip read-only requests
		return !MUTATING_METHODS.contains(request.getMethod());
	}

	/**
	 * Core filter logic.
	 *
	 * <p>
	 * Validates presence of X-CUser header and binds it to MDC for downstream
	 * logging and auditing.
	 * </p>
	 */
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		String cuser = request.getHeader("X-CUser");

		// Enforce X-CUser header
		if (cuser == null || cuser.isBlank()) {
			response.sendError(HttpStatus.BAD_REQUEST.value(),
					"X-CUser header is mandatory for system CREATE, UPDATE, and DELETE operations");
			return;
		}

		// Bind CUser to MDC for logging & auditing
		MDC.put("cuser", cuser);

		try {
			filterChain.doFilter(request, response);
		} finally {
			// Always clean MDC to avoid thread-leakage
			MDC.remove("cuser");
		}
	}
}
