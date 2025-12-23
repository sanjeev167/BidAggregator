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
import com.pxil.dtos.sec.AppGroupDto;
import com.pxil.services.sec.AppGroupService;

import jakarta.servlet.http.HttpServletRequest;

/**
 * REST Controller: AppGroupController
 *
 * Purpose:
 * --------
 * Provides RESTful endpoints for managing application groups in the system.
 * Delegates business logic to {@link AppGroupService} and wraps responses using
 * {@link ApiResponse<T>} for consistent API structure.
 *
 * Key Features:
 * -------------
 * - CRUD operations for application groups (Create, Read, Update, Delete)
 * - UUID-based resource identification
 * - Trace ID logging via MDC for distributed tracing
 * - Execution time measurement for performance monitoring
 * - Consistent success and error response structure
 *
 * Base Path:
 * ----------
 * /api/secure/app-groups
 *
 * Authoring Information:
 * ---------------------
 * Author : Sanjeev Kumar
 * Date   : 14-Dec-2025
 * Version: 1.0
 */

@RestController
@RequestMapping("/api/secure/admin/app-groups")
public class AppGroupController extends BaseController {

	private final AppGroupService appGroupService;

	public AppGroupController(AppGroupService appGroupService) {
		this.appGroupService = appGroupService;
	}

	// =================================================================
	// 🔹 CREATE
	// =================================================================
	/**
	 * Creates a new application group.
	 *
	 * @param groupDto DTO containing group details
	 * @param request  HTTP servlet request for trace and URL info
	 * @return ApiResponse containing the created AppGroupDto
	 */
	@PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_SUPER_ADMIN')")
	@PostMapping("/create")
	public ResponseEntity<ApiResponse<AppGroupDto>> createGroup(@RequestBody AppGroupDto groupDto,
			HttpServletRequest request) {
		long start = startTimer();

		AppGroupDto created = appGroupService.createGroup(groupDto);

		return ResponseEntity.ok(ApiResponse.success(created, "Group created successfully", getTraceId(),
				request.getRequestURI(), getDuration(start), groupDto));
	}

	// =================================================================
	// 🔹 UPDATE
	// =================================================================
	/**
	 * Updates an existing application group.
	 *
	 * @param id       UUID of the group to update
	 * @param groupDto DTO containing updated group details
	 * @param request  HTTP servlet request for trace and URL info
	 * @return ApiResponse containing the updated AppGroupDto
	 */
	@PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_SUPER_ADMIN')")
	@PutMapping("/update/{id}")
	public ResponseEntity<ApiResponse<AppGroupDto>> updateGroup(@PathVariable UUID id,
			@RequestBody AppGroupDto groupDto, HttpServletRequest request) {
		long start = startTimer();

		AppGroupDto updated = appGroupService.updateGroup(id, groupDto);

		return ResponseEntity.ok(ApiResponse.success(updated, "Group updated successfully", getTraceId(),
				request.getRequestURI(), getDuration(start), groupDto));
	}

	// =================================================================
	// 🔹 DELETE
	// =================================================================
	/**
	 * Deletes an application group by ID.
	 *
	 * @param id      UUID of the group to delete
	 * @param request HTTP servlet request for trace and URL info
	 * @return ApiResponse containing boolean success status
	 */
	@PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_SUPER_ADMIN')")
	@DeleteMapping("/{id}")
	public ResponseEntity<ApiResponse<Boolean>> deleteGroup(@PathVariable UUID id, HttpServletRequest request) {
		long start = startTimer();

		appGroupService.deleteGroup(id);

		return ResponseEntity.ok(ApiResponse.success(true, "Group deleted successfully", getTraceId(),
				request.getRequestURI(), getDuration(start), id));
	}

	// =================================================================
	// 🔹 FETCH BY ID
	// =================================================================
	/**
	 * Retrieves an application group by UUID.
	 *
	 * @param id      UUID of the group to fetch
	 * @param request HTTP servlet request for trace and URL info
	 * @return ApiResponse containing the AppGroupDto
	 */
	@PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_SUPER_ADMIN')")
	@GetMapping("/{id}")
	public ResponseEntity<ApiResponse<AppGroupDto>> getGroupById(@PathVariable UUID id, HttpServletRequest request) {
		long start = startTimer();

		AppGroupDto groupDto = appGroupService.getGroupById(id);

		return ResponseEntity.ok(ApiResponse.success(groupDto, "Group fetched successfully", getTraceId(),
				request.getRequestURI(), getDuration(start), id));
	}

	// =================================================================
	// 🔹 FETCH ALL
	// =================================================================
	/**
	 * Retrieves all application groups.
	 *
	 * @param request HTTP servlet request for trace and URL info
	 * @return ApiResponse containing list of AppGroupDto
	 */
	@PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_SUPER_ADMIN')")
	@GetMapping("/list")
	public ResponseEntity<ApiResponse<List<AppGroupDto>>> getAllGroups(HttpServletRequest request) {

		long start = startTimer();
		List<AppGroupDto> groups = appGroupService.getAllGroups();

		return ResponseEntity.ok(ApiResponse.success(groups, "All groups fetched successfully", getTraceId(),
				request.getRequestURI(), getDuration(start), null));
	}
}
