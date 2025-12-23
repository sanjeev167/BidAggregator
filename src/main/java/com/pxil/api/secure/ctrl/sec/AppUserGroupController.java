package com.pxil.api.secure.ctrl.sec;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pxil.config.ApiResponse;
import com.pxil.ctrl.base.BaseController;
import com.pxil.dtos.sec.AppUserGroupDto;
import com.pxil.services.sec.AppUserGroupService;

import jakarta.servlet.http.HttpServletRequest;

/**
 * REST Controller: AppUserGroupController
 *
 * Purpose:
 * --------
 * Provides RESTful endpoints for managing mappings between application users
 * and groups. Delegates business logic to {@link AppUserGroupService} and wraps
 * all responses consistently using {@link ApiResponse<T>}.
 *
 * Key Features:
 * -------------
 * - Assign users to groups
 * - Update existing user-group mappings
 * - Fetch mappings by UUID or all mappings
 * - Delete mappings (soft delete handled in service layer)
 * - Trace ID logging via MDC for distributed tracing
 * - Execution time measurement for monitoring
 * - Role-based access control with {@code @PreAuthorize} (ADMIN only)
 *
 * Base Path:
 * ----------
 * /api/secure/user-groups
 *
 * Authoring Information:
 * ---------------------
 * Author : Sanjeev Kumar
 * Date   : 14-Dec-2025
 * Version: 1.0
 */

@RestController
@RequestMapping("/api/secure/admin/user-groups")
public class AppUserGroupController extends BaseController {

	private final AppUserGroupService appUserGroupService;

	public AppUserGroupController(AppUserGroupService appUserGroupService) {
		this.appUserGroupService = appUserGroupService;
	}

	// =================================================================
	// 🔹 CREATE
	// =================================================================
	/**
	 * Creates a new user-group mapping.
	 *
	 * @param dto     DTO containing user and group IDs
	 * @param request HTTP servlet request for trace and URL info
	 * @return ApiResponse containing the created AppUserGroupDto
	 */
	@PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_SUPER_ADMIN')")
	@PostMapping("/create")
	public ResponseEntity<ApiResponse<AppUserGroupDto>> createMapping(@RequestBody AppUserGroupDto dto,
			HttpServletRequest request) {

		long start = startTimer();
		AppUserGroupDto created = appUserGroupService.createMapping(dto);

		return ResponseEntity.ok(ApiResponse.success(created, "User-group mapping created successfully", getTraceId(),
				request.getRequestURI(), getDuration(start), dto));
	}

	// =================================================================
	// 🔹 UPDATE
	// =================================================================
	/**
	 * Updates an existing user-group mapping.
	 *
	 * @param id      UUID of the mapping to update
	 * @param dto     DTO containing updated mapping info
	 * @param request HTTP servlet request for trace and URL info
	 * @return ApiResponse containing the updated AppUserGroupDto
	 */
	@PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_SUPER_ADMIN')")
	@PutMapping("/update/{id}")
	public ResponseEntity<ApiResponse<AppUserGroupDto>> updateMapping(@PathVariable UUID id,
			@RequestBody AppUserGroupDto dto, HttpServletRequest request) {

		long start = startTimer();
		AppUserGroupDto updated = appUserGroupService.updateMapping(id, dto);

		return ResponseEntity.ok(ApiResponse.success(updated, "User-group mapping updated successfully", getTraceId(),
				request.getRequestURI(), getDuration(start), dto));
	}

	// =================================================================
	// 🔹 DELETE
	// =================================================================
	/**
	 * Deletes a user-group mapping by UUID (soft delete handled in service layer).
	 *
	 * @param id      UUID of the mapping to delete
	 * @param request HTTP servlet request for trace and URL info
	 * @return ApiResponse containing boolean success status
	 */
	@PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_SUPER_ADMIN')")
	@DeleteMapping("/{id}")
	public ResponseEntity<ApiResponse<Boolean>> deleteMapping(@PathVariable UUID id, HttpServletRequest request) {

		long start = startTimer();
		appUserGroupService.deleteMapping(id);

		return ResponseEntity.ok(ApiResponse.success(true, "User-group mapping deleted successfully", getTraceId(),
				request.getRequestURI(), getDuration(start), id));
	}

	// =================================================================
	// 🔹 FETCH BY ID
	// =================================================================
	/**
	 * Retrieves a user-group mapping by UUID.
	 *
	 * @param id      UUID of the mapping to fetch
	 * @param request HTTP servlet request for trace and URL info
	 * @return ApiResponse containing the AppUserGroupDto
	 */
	@PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_SUPER_ADMIN')")
	@GetMapping("/{id}")
	public ResponseEntity<ApiResponse<AppUserGroupDto>> getMappingById(@PathVariable UUID id,
			HttpServletRequest request) {

		long start = startTimer();
		AppUserGroupDto dto = appUserGroupService.getMappingById(id);

		return ResponseEntity.ok(ApiResponse.success(dto, "User-group mapping fetched successfully", getTraceId(),
				request.getRequestURI(), getDuration(start), id));
	}

	// =================================================================
	// 🔹 FETCH ALL
	// =================================================================
	/**
	 * Retrieves all user-group mappings.
	 *
	 * @param request HTTP servlet request for trace and URL info
	 * @return ApiResponse containing list of AppUserGroupDto
	 */
	@PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_SUPER_ADMIN')")
	@GetMapping("/list")
	public ResponseEntity<ApiResponse<List<AppUserGroupDto>>> getAllMappings(HttpServletRequest request) {

		long start = startTimer();
		List<AppUserGroupDto> list = appUserGroupService.getAllMappings();

		return ResponseEntity.ok(ApiResponse.success(list, "All user-group mappings fetched successfully", getTraceId(),
				request.getRequestURI(), getDuration(start), null));
	}
}
