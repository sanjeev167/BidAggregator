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
import com.pxil.dtos.sec.AppGroupRoleDto;
import com.pxil.services.sec.AppGroupRoleService;

import jakarta.servlet.http.HttpServletRequest;

/**
 * REST Controller: AppGroupRoleController
 *
 * Purpose:
 * --------
 * Provides RESTful endpoints for managing group-role mappings in the system.
 * Delegates business logic to {@link AppGroupRoleService} and wraps responses
 * using {@link ApiResponse<T>} for consistent API structure.
 *
 * Key Features:
 * -------------
 * - CRUD operations for group-role mappings
 * - UUID-based resource identification
 * - Trace ID logging via MDC for distributed tracing
 * - Execution time measurement for performance monitoring
 * - Role-based access control using Spring Security's {@code @PreAuthorize}
 * - Consistent success and error response structure
 *
 * Base Path:
 * ----------
 * /api/secure/group-roles
 *
 * Authoring Information:
 * ---------------------
 * Author : Sanjeev Kumar
 * Date   : 14-Dec-2025
 * Version: 1.0
 */

@RestController
@RequestMapping("/api/secure/admin/group-roles")
public class AppGroupRoleController extends BaseController {

	private final AppGroupRoleService appGroupRoleService;

	public AppGroupRoleController(AppGroupRoleService appGroupRoleService) {
		this.appGroupRoleService = appGroupRoleService;
	}

	// =================================================================
	// 🔹 CREATE
	// =================================================================
	/**
	 * Creates a new group-role mapping.
	 *
	 * @param dto     DTO containing mapping details
	 * @param request HTTP servlet request for trace and URL info
	 * @return ApiResponse containing the created AppGroupRoleDto
	 */
	@PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_SUPER_ADMIN')")
	@PostMapping("/create")
	public ResponseEntity<ApiResponse<AppGroupRoleDto>> createMapping(@RequestBody AppGroupRoleDto dto,
			HttpServletRequest request) {

		long start = startTimer();
		AppGroupRoleDto created = appGroupRoleService.createMapping(dto);

		return ResponseEntity.ok(ApiResponse.success(created, "Group-role mapping created successfully", getTraceId(),
				request.getRequestURI(), getDuration(start), dto));
	}

	// =================================================================
	// 🔹 UPDATE
	// =================================================================
	/**
	 * Updates an existing group-role mapping.
	 *
	 * @param id      UUID of the mapping to update
	 * @param dto     DTO containing updated mapping details
	 * @param request HTTP servlet request for trace and URL info
	 * @return ApiResponse containing the updated AppGroupRoleDto
	 */
	@PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_SUPER_ADMIN')")
	@PutMapping("/update/{id}")
	public ResponseEntity<ApiResponse<AppGroupRoleDto>> updateMapping(@PathVariable UUID id,
			@RequestBody AppGroupRoleDto dto, HttpServletRequest request) {

		long start = startTimer();
		AppGroupRoleDto updated = appGroupRoleService.updateMapping(id, dto);

		return ResponseEntity.ok(ApiResponse.success(updated, "Group-role mapping updated successfully", getTraceId(),
				request.getRequestURI(), getDuration(start), dto));
	}

	// =================================================================
	// 🔹 DELETE
	// =================================================================
	/**
	 * Deletes a group-role mapping by ID (soft delete handled in service).
	 *
	 * @param id      UUID of the mapping to delete
	 * @param request HTTP servlet request for trace and URL info
	 * @return ApiResponse containing boolean success status
	 */
	@PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_SUPER_ADMIN')")
	@DeleteMapping("/{id}")
	public ResponseEntity<ApiResponse<Boolean>> deleteMapping(@PathVariable UUID id, HttpServletRequest request) {

		long start = startTimer();
		appGroupRoleService.deleteMapping(id);

		return ResponseEntity.ok(ApiResponse.success(true, "Group-role mapping deleted successfully", getTraceId(),
				request.getRequestURI(), getDuration(start), id));
	}

	// =================================================================
	// 🔹 FETCH BY ID
	// =================================================================
	/**
	 * Retrieves a group-role mapping by UUID.
	 *
	 * @param id      UUID of the mapping to fetch
	 * @param request HTTP servlet request for trace and URL info
	 * @return ApiResponse containing the AppGroupRoleDto
	 */
	@PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_SUPER_ADMIN')")
	@GetMapping("/{id}")
	public ResponseEntity<ApiResponse<AppGroupRoleDto>> getMappingById(@PathVariable UUID id,
			HttpServletRequest request) {

		long start = startTimer();
		AppGroupRoleDto dto = appGroupRoleService.getMappingById(id);

		return ResponseEntity.ok(ApiResponse.success(dto, "Group-role mapping fetched successfully", getTraceId(),
				request.getRequestURI(), getDuration(start), id));
	}

	// =================================================================
	// 🔹 FETCH ALL
	// =================================================================
	/**
	 * Retrieves all group-role mappings.
	 *
	 * @param request HTTP servlet request for trace and URL info
	 * @return ApiResponse containing list of AppGroupRoleDto
	 */
	@PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_SUPER_ADMIN')")
	@GetMapping("/list")
	public ResponseEntity<ApiResponse<List<AppGroupRoleDto>>> getAllMappings(HttpServletRequest request) {

		long start = startTimer();
		List<AppGroupRoleDto> list = appGroupRoleService.getAllMappings();

		return ResponseEntity.ok(ApiResponse.success(list, "All group-role mappings fetched successfully", getTraceId(),
				request.getRequestURI(), getDuration(start), null));
	}
}
