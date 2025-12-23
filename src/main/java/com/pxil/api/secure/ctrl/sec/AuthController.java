package com.pxil.api.secure.ctrl.sec;

import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pxil.config.jwt.JwtService;
import com.pxil.entities.sec.AppUser;
import com.pxil.entities.sec.UserToken;
import com.pxil.repo.sec.AppUserRepository;

/**
 * REST Controller: AuthController
 *
 * Purpose:
 * --------
 * Provides a unified login endpoint for both SYSTEM and REGULAR users.
 *
 * Authentication Behavior:
 * ------------------------
 * - SYSTEM users: authenticated via username/password; roles checked; no JWT issued.
 * - REGULAR users: authenticated and issued a JWT including user roles in claims.
 *
 * Roles & Permissions:
 * -------------------
 * Fetched from {@link UserDetails#getAuthorities()}. SYSTEM role users are treated
 * differently regarding token issuance.
 *
 * Response Structure:
 * -------------------
 * - username: String
 * - roles: List<String>
 * - token: String (present only for REGULAR users)
 * - message: Info message for SYSTEM users
 *
 * Endpoints:
 * ----------
 * - POST /auth/login — Authenticates users and optionally returns a JWT token
 *
 * Authoring Information:
 * ---------------------
 * Author : Sanjeev Kumar
 * Date   : 14-Dec-2025
 * Version: 1.0
 */

@RestController
@RequestMapping("/auth")
public class AuthController {

	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;
	private final AppUserRepository userRepository;

	public AuthController(AuthenticationManager authenticationManager, JwtService jwtService,
			AppUserRepository userRepository) {
		this.authenticationManager = authenticationManager;
		this.jwtService = jwtService;
		this.userRepository = userRepository;
	}

	// =================================================================
	// 🔹 LOGIN
	// =================================================================
	/**
	 * Authenticates a user based on username and password.
	 * <p>
	 * SYSTEM users: return info without JWT. <br>
	 * REGULAR users: generate JWT token with user roles.
	 *
	 * @param request LoginRequest containing username and password
	 * @return ResponseEntity with user info and optional JWT token
	 */
	@PostMapping("/login")
	public ResponseEntity<?> login(@RequestBody LoginRequest request) {

		// Authenticate credentials via AuthenticationManager
		Authentication authentication = authenticationManager
				.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

		UserDetails userDetails = (UserDetails) authentication.getPrincipal();

		// Load full AppUser from DB
		AppUser appUser = userRepository.findByUsername(userDetails.getUsername())
				.orElseThrow(() -> new RuntimeException("User not found"));

		// Check if SYSTEM user (roles contain "ROLE_SYSTEM")
		boolean isSystemUser = userDetails.getAuthorities().stream().map(GrantedAuthority::getAuthority)
				.anyMatch(auth -> auth.equalsIgnoreCase("ROLE_SYSTEM"));

		if (isSystemUser) {
			// SYSTEM users: return info without JWT
			return ResponseEntity.ok(Map.of(
					"username", userDetails.getUsername(), "roles", userDetails.getAuthorities().stream()
							.map(GrantedAuthority::getAuthority).collect(Collectors.toList()),
					"message", "Authenticated as SYSTEM user, no token issued"));
		} else {
			// REGULAR users: generate JWT token with AppUser.id as subject
			Map<String, Object> claims = Map.of("roles", userDetails.getAuthorities().stream()
					.map(GrantedAuthority::getAuthority).collect(Collectors.toList()));

			UserToken token = jwtService.generateUserToken(appUser, claims, jwtService.accessTokenTtlMs());

			return ResponseEntity.ok(Map.of("username", userDetails.getUsername(), "roles", claims.get("roles"),
					"token", token.getAccessToken()));
		}
	}

	// =================================================================
	// 🔹 LOGIN REQUEST DTO
	// =================================================================
	/**
	 * DTO for login request payload.
	 */
	public static class LoginRequest {
		private String username;
		private String password;

		public String getUsername() {
			return username;
		}

		public void setUsername(String username) {
			this.username = username;
		}

		public String getPassword() {
			return password;
		}

		public void setPassword(String password) {
			this.password = password;
		}
	}
}
