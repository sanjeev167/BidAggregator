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
import com.pxil.dtos.sec.AppRoleDto;
import com.pxil.services.sec.AppRoleService;

import jakarta.servlet.http.HttpServletRequest;

/**
 * REST Controller: AppRoleController
 *
 * Purpose:
 * --------
 * Provides RESTful endpoints for managing application roles. Delegates all
 * business logic to {@link AppRoleService} and returns standardized responses
 * using {@link ApiResponse<T>}.
 *
 * Key Features:
 * -------------
 * - CRUD operations for application roles
 * - UUID-based resource identification
 * - Trace ID logging via MDC for distributed tracing
 * - Execution time measurement for monitoring
 * - Role-based access control with {@code @PreAuthorize} (ADMIN only)
 * - Soft delete handled in service layer
 *
 * Base Path:
 * ----------
 * /api/secure/app-roles
 *
 * Authoring Information:
 * ---------------------
 * Author : Sanjeev Kumar
 * Date   : 14-Dec-2025
 * Version: 1.0
 */

@RestController
@RequestMapping("/api/secure/admin/app-roles")
public class AppRoleController extends BaseController {

	private final AppRoleService appRoleService;

	public AppRoleController(AppRoleService appRoleService) {
		this.appRoleService = appRoleService;
	}

	// =================================================================
	// 🔹 CREATE
	// =================================================================
	/**
	 * Creates a new application role.
	 *
	 * @param roleDto DTO containing role details
	 * @param request HTTP servlet request for trace and URL info
	 * @return ApiResponse containing the created AppRoleDto
	 */
	@PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_SUPER_ADMIN')")
	@PostMapping("/create")
	public ResponseEntity<ApiResponse<AppRoleDto>> createRole(@RequestBody AppRoleDto roleDto,
			HttpServletRequest request) {
		long start = startTimer();
		AppRoleDto created = appRoleService.createRole(roleDto);

		return ResponseEntity.ok(ApiResponse.success(created, "Role created successfully", getTraceId(),
				request.getRequestURI(), getDuration(start), roleDto));
	}

	// =================================================================
	// 🔹 UPDATE
	// =================================================================
	/**
	 * Updates an existing application role.
	 *
	 * @param id      UUID of the role to update
	 * @param roleDto DTO containing updated role details
	 * @param request HTTP servlet request for trace and URL info
	 * @return ApiResponse containing the updated AppRoleDto
	 */
	@PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_SUPER_ADMIN')")
	@PutMapping("/update/{id}")
	public ResponseEntity<ApiResponse<AppRoleDto>> updateRole(@PathVariable UUID id, @RequestBody AppRoleDto roleDto,
			HttpServletRequest request) {
		long start = startTimer();
		AppRoleDto updated = appRoleService.updateRole(id, roleDto);

		return ResponseEntity.ok(ApiResponse.success(updated, "Role updated successfully", getTraceId(),
				request.getRequestURI(), getDuration(start), roleDto));
	}

	// =================================================================
	// 🔹 DELETE
	// =================================================================
	/**
	 * Deletes an application role by UUID (soft delete handled in service layer).
	 *
	 * @param id      UUID of the role to delete
	 * @param request HTTP servlet request for trace and URL info
	 * @return ApiResponse containing boolean success status
	 */
	@PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_SUPER_ADMIN')")
	@DeleteMapping("/{id}")
	public ResponseEntity<ApiResponse<Boolean>> deleteRole(@PathVariable UUID id, HttpServletRequest request) {
		long start = startTimer();
		appRoleService.deleteRole(id);

		return ResponseEntity.ok(ApiResponse.success(true, "Role deleted successfully", getTraceId(),
				request.getRequestURI(), getDuration(start), id));
	}

	// =================================================================
	// 🔹 FETCH BY ID
	// =================================================================
	/**
	 * Retrieves an application role by UUID.
	 *
	 * @param id      UUID of the role to fetch
	 * @param request HTTP servlet request for trace and URL info
	 * @return ApiResponse containing the AppRoleDto
	 */
	@PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_SUPER_ADMIN')")
	@GetMapping("/{id}")
	public ResponseEntity<ApiResponse<AppRoleDto>> getRoleById(@PathVariable UUID id, HttpServletRequest request) {
		long start = startTimer();
		AppRoleDto roleDto = appRoleService.getRoleById(id);

		return ResponseEntity.ok(ApiResponse.success(roleDto, "Role fetched successfully", getTraceId(),
				request.getRequestURI(), getDuration(start), id));
	}

	// =================================================================
	// 🔹 FETCH ALL
	// =================================================================
	/**
	 * Retrieves all application roles.
	 *
	 * @param request HTTP servlet request for trace and URL info
	 * @return ApiResponse containing list of AppRoleDto
	 */
	@PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_SUPER_ADMIN')")
	@GetMapping("/list")
	public ResponseEntity<ApiResponse<List<AppRoleDto>>> getAllRoles(HttpServletRequest request) {
		long start = startTimer();
		List<AppRoleDto> roles = appRoleService.getAllRoles();

		return ResponseEntity.ok(ApiResponse.success(roles, "All roles fetched successfully", getTraceId(),
				request.getRequestURI(), getDuration(start), null));
	}
}
