package com.pxil.config.filters;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.pxil.config.jwt.JwtClaims;
import com.pxil.config.jwt.JwtService;
import com.pxil.entities.sec.AppUser;
import com.pxil.repo.sec.AppUserRepository;
import com.pxil.repo.sec.UserTokenRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * =====================================================================================================
 * <b>JwtAuthFilter</b>
 * =====================================================================================================
 *
 * <p>
 * This filter enforces JWT-based authentication for all secured API endpoints
 * under the path prefix <b>/api/secure/**</b>. It is responsible for:
 * </p>
 *
 * <ul>
 * <li>Extracting the Bearer token from the <i>Authorization</i> header</li>
 * <li>Validating the JWT (signature, expiry, integrity and clock-skew
 * tolerance)</li>
 * <li>Checking token status (revoked / inactive)</li>
 * <li>Loading the authenticated user from the database</li>
 * <li>Building the Spring Security {@link Authentication} object</li>
 * <li>Populating MDC values for structured logging:
 * <ul>
 * <li>traceId</li>
 * <li>ipAddress</li>
 * <li>username</li>
 * <li>userId</li> * 
 * <li>dynamicLogPath</li>
 * </ul>
 * </li>
 * </ul>
 *
 * <p>
 * This filter executes exactly once per request (via
 * {@link OncePerRequestFilter}) and ensures complete MDC cleanup after each
 * request to prevent cross-thread contamination when running in thread pools.
 * </p>
 *
 * <h3>Special Behaviors</h3>
 * <ul>
 * <li><b>Login Phase (Phase-0):</b> When the login endpoint
 * (<code>/auth/login</code>) is accessed, MDC is prepared with early metadata
 * so that pre-authentication logs (security logs, failures, attempts) also
 * write into structured folders.</li>
 *
 * <li><b>Dynamic Logging Path:</b> For authenticated requests, the log folder
 * is structured as:
 * 
 * <pre>
 *       {day}/{ipAddress}/{username}
 * </pre>
 * 
 * For login attempts:
 * 
 * <pre>
 *       {day}/{ipAddress}/login_{sessionId}
 * </pre>
 * 
 * </li>
 *
 * <li><b>Clock Skew Handling:</b> A tolerance of ±60 seconds is allowed to
 * account for minimal time synchronization discrepancies between systems.</li>
 * </ul>
 *
 * <h3>Thread-Safety</h3>
 * <p>
 * User roles are cached in-memory using {@link ConcurrentHashMap} (per user →
 * role set) to improve performance and reduce database lookups.
 * </p>
 *
 * <h3>Notes</h3>
 * <ul>
 * <li>This filter must run <b>after</b> Spring’s built-in filters that handle
 * CORS, error translation, session management, etc.</li>
 * <li>It applies only to URLs starting with <code>/api/secure/</code>.</li>
 * <li>All validation failures send a clean 401 response in JSON format.</li>
 * <li>No exceptions are propagated beyond this filter, ensuring consistent API
 * behavior.</li>
 * </ul>
 *
 * <h3>Author:</h3> Sanjeev Kumar
 * <h3>Version:</h3> 1.6 (Optimized dynamic folder creation logic)
 * <h3>Last Modified:</h3> 21-Dec-2025
 *
 * =====================================================================================================
 */

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

	private static final Logger log = LoggerFactory.getLogger(JwtAuthFilter.class);

	/** Allowed clock skew window (±60 seconds) for JWT time validation */
	private static final long CLOCK_SKEW_SECONDS = 60;

	private final JwtService jwtService;
	private final AppUserRepository userRepo;
	private final UserTokenRepository tokenRepo;

	/** Local in-memory cache storing roles per userId */
	private final ConcurrentHashMap<UUID, Set<String>> authoritiesCache = new ConcurrentHashMap<>();

	/** Constructor injection */
	public JwtAuthFilter(JwtService jwtService, AppUserRepository userRepo, UserTokenRepository tokenRepo) {
		this.jwtService = jwtService;
		this.userRepo = userRepo;
		this.tokenRepo = tokenRepo;
	}

	// =========================================================================================================
	// 1. FILTER APPLICABILITY
	// =========================================================================================================
	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		String path = request.getServletPath();
		// Apply JWT authentication only for /api/secure/** endpoints
		return !path.startsWith("/api/secure/");
	}

	// =========================================================================================================
	// 2. MAIN FILTER EXECUTION
	// =========================================================================================================
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {

		try {

			// If context already has authentication, skip re-processing
			if (SecurityContextHolder.getContext().getAuthentication() != null) {
				log.debug("[JWT-FILTER] SecurityContext already populated → skipping");
				chain.doFilter(request, response);
				return;
			}

			// Extract Bearer token from Authorization header
			String tokenValue = extractBearerToken(request);
			if (tokenValue == null) {
				sendUnauthorized(response, "Missing Bearer token");

				return;
			}

			JwtClaims claims;
			try {
				claims = jwtService.parseAndValidate(tokenValue);

				// Initialize MDC values immediately after token validation
				initMDCWithToken(request, response, claims);
			} catch (Exception ex) {
				log.error("[JWT-FILTER] JWT parse/validation failed", ex);
				sendUnauthorized(response, "Invalid or expired JWT token");
				return;
			}

			log.info("[JWT-FILTER] Token validated | tokenId={} | username={} | userId={}", claims.getTokenId(),
					claims.getUsername(), claims.getUserId());

			// Basic JWT structural checks
			if (claims.getTokenId() == null) {
				sendUnauthorized(response, "Token missing identifier");
				return;
			}

			// Validate token is not revoked or inactive
			if (!isTokenActive(claims.getTokenId())) {
				sendUnauthorized(response, "Token revoked or inactive");
				return;
			}

			// Validate token contains userId
			if (claims.getUserId() == null) {
				sendUnauthorized(response, "Token missing user");
				return;
			}

			// Check issuedAt and expiration timestamps with skew tolerance
			if (!isWithinClockSkew(claims)) {
				sendUnauthorized(response, "JWT timing violation");
				return;
			}

			// Load user entity from DB
			AppUser user = loadUser(claims.getUserId());

			// Populate additional MDC values
			populateUserMDC(user);

			// -----------------------------------------------------------------------------------------
			// Build structured dynamic logging path based on date/IP/user
			// -----------------------------------------------------------------------------------------
			String today = sanitizePath(LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
			String ip = sanitizePath(resolveClientIp(request));
			String username = sanitizePath(user.getUsername());
			String session = sanitizePath(resolveSessionId(request));
			MDC.put("dynamicLogPath", today + "/BA_Users/" + ip + "/" + username);

			// Build Spring Security Authentication object
			Authentication auth = new UsernamePasswordAuthenticationToken(user, null, getAuthorities(user));
			SecurityContextHolder.getContext().setAuthentication(auth);

			log.info("[JWT-FILTER] Authentication SUCCESS | username={}", user.getUsername());

			chain.doFilter(request, response);

		} finally {
			// Ensure thread-bound MDC does not leak
			MDC.clear();
		}
	}

	// =========================================================================================================
	// 3. MDC INITIALIZATION AFTER TOKEN VALIDATION
	// =========================================================================================================
	private void initMDCWithToken(HttpServletRequest request, HttpServletResponse response, JwtClaims claims)
			throws IOException {

		// Use traceId from header or generate one
		String traceId = request.getHeader("X-Trace-Id");
		if (traceId == null || traceId.isBlank()) {
			traceId = UUID.randomUUID().toString();
		}

		String day = sanitizePath(LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
		String ip = sanitizePath(resolveClientIp(request));
		String username = sanitizePath(claims.getUsername());
		String session = sanitizePath(resolveSessionId(request));
		MDC.put("traceId", traceId);
		MDC.put("ipAddress", ip);
		MDC.put("username", username);
		MDC.put("day", day);

		// Standard dynamic folder pattern
		MDC.put("dynamicLogPath", day + "/BA_Users/" + ip + "/" + username);

		// Send traceId back to client for correlation
		response.setHeader("X-Trace-Id", traceId);
	}

	// =========================================================================================================
	// 4. TOKEN HANDLING UTILITIES
	// =========================================================================================================
	private String extractBearerToken(HttpServletRequest request) {
		String header = request.getHeader("Authorization");

		if (header == null || !header.startsWith("Bearer ")) {
			log.warn("[JWT-FILTER] Missing/Invalid Authorization header | URI={}", request.getRequestURI());
			return null;
		}

		String token = header.substring(7).trim();
		return token.isEmpty() ? null : token;
	}

	private boolean isTokenActive(UUID tokenId) {
		return tokenRepo.findByIdWithUser(tokenId)
				.map(token -> !token.isRevoked() && token.getUser() != null && token.getUser().isActive())
				.orElse(false);
	}

	private boolean isWithinClockSkew(JwtClaims claims) {
		Instant now = Instant.now();
		Instant issued = claims.getIssuedAt().toInstant();
		Instant expires = claims.getExpiration().toInstant();
		return issued.minusSeconds(CLOCK_SKEW_SECONDS).isBefore(now)
				&& expires.plusSeconds(CLOCK_SKEW_SECONDS).isAfter(now);
	}

	private AppUser loadUser(UUID userId) {
		return userRepo.findById(userId).orElseThrow(() -> new BadCredentialsException("User not found or inactive"));
	}

	// =========================================================================================================
	// 5. MDC USER POPULATION
	// =========================================================================================================
	private void populateUserMDC(AppUser user) {
		MDC.put("userId", user.getId().toString());
		MDC.put("username", user.getUsername());
	}

	private String resolveClientIp(HttpServletRequest request) {
		String xff = request.getHeader("X-Forwarded-For");
		if (xff != null && !xff.isBlank()) {
			return xff.split(",")[0].trim();
		}
		return request.getRemoteAddr();
	}

	private String resolveSessionId(HttpServletRequest request) {
		return request.getSession(false) != null ? request.getSession(false).getId() : "-";
	}

	// =========================================================================================================
	// 6. ROLE RESOLUTION
	// =========================================================================================================
	private List<GrantedAuthority> getAuthorities(AppUser user) {
		List<String> roleNames = userRepo.findRoleNamesByUsername(user.getUsername());
		Set<String> roles = roleNames.stream().map(String::toUpperCase).collect(Collectors.toSet());

		// Store roles in cache
		authoritiesCache.put(user.getId(), roles);

		return roles.stream().map(SimpleGrantedAuthority::new).collect(Collectors.toList());
	}

	// =========================================================================================================
	// 7. 401 RESPONSE GENERATION
	// =========================================================================================================
	private void sendUnauthorized(HttpServletResponse response, String message) throws IOException {
		response.setStatus(HttpStatus.UNAUTHORIZED.value());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		response.getWriter().write("{\"error\": \"" + message + "\"}");
	}

	/**
	 * Converts unsafe filesystem characters into safe ones for logging paths.
	 */
	private String sanitizePath(String input) {
		if (input == null || input.isBlank())
			return "unknown";
		return input.replaceAll("[\\\\/:*?\"<>|]", "_"); // Ensure Windows-friendly folder names
	}
}
