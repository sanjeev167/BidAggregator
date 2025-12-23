package com.pxil.api.system.ctrl.test;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller: SystemTestController
 *
 * Purpose:
 * --------
 * Dummy controller used to validate SYSTEM-level SecurityFilterChain.
 *
 * Security:
 * ---------
 * - Secured by systemSecurityChain
 * - Requires ROLE_SYSTEM
 * - Uses HTTP Basic authentication
 *
 * Endpoint:
 * ---------
 * GET /api/system/test
 * 
 * Author : Sanjeev Kumar  
 * Since  : 13-Dec-2025  
 * Layer  : AOP / Observability / Logging
 */
@RestController
@RequestMapping("/api/system")
public class SystemTestController {

	@GetMapping("/test")
	@PreAuthorize("hasAnyAuthority('ROLE_SYSTEM')")
	public ResponseEntity<String> testSystemAccess() {
		return ResponseEntity.ok("SYSTEM access granted");
	}
}
