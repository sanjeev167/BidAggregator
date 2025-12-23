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
import com.pxil.dtos.sec.AppUserDto;
import com.pxil.services.sec.AppUserService;

import jakarta.servlet.http.HttpServletRequest;

/**
 * REST Controller: AppUserController
 *
 * Purpose:
 * --------
 * Provides RESTful endpoints for managing application users. Delegates business
 * logic to {@link AppUserService} and wraps all responses consistently using
 * {@link ApiResponse<T>}.
 *
 * Key Features:
 * -------------
 * - CRUD operations for application users
 * - UUID-based resource identification
 * - Trace ID logging via MDC for distributed tracing
 * - Execution time measurement for monitoring
 * - Role-based access control with {@code @PreAuthorize} (ADMIN only)
 * - Soft delete handled in service layer
 *
 * Base Path:
 * ----------
 * /api/secure/app-users
 *
 * Authoring Information:
 * ---------------------
 * Author : Sanjeev Kumar
 * Date   : 14-Dec-2025
 * Version: 1.0
 */

@RestController
@RequestMapping("/api/secure/admin/app-users")
public class AppUserController extends BaseController {

	private final AppUserService appUserService;

	public AppUserController(AppUserService appUserService) {
		this.appUserService = appUserService;
	}

	// =================================================================
	// 🔹 CREATE
	// =================================================================
	/**
	 * Creates a new application user.
	 *
	 * @param userDto DTO containing user details
	 * @param request HTTP servlet request for trace and URL info
	 * @return ApiResponse containing the created AppUserDto
	 */
	@PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_SUPER_ADMIN')")
	@PostMapping("/create")
	public ResponseEntity<ApiResponse<AppUserDto>> createUser(@RequestBody AppUserDto userDto,
			HttpServletRequest request) {

		long start = startTimer();
		AppUserDto created = appUserService.createUser(userDto);

		return ResponseEntity.ok(ApiResponse.success(created, "User created successfully", getTraceId(),
				request.getRequestURI(), getDuration(start), userDto));
	}

	// =================================================================
	// 🔹 UPDATE
	// =================================================================
	/**
	 * Updates an existing application user.
	 *
	 * @param id      UUID of the user to update
	 * @param userDto DTO containing updated user details
	 * @param request HTTP servlet request for trace and URL info
	 * @return ApiResponse containing the updated AppUserDto
	 */
	@PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_SUPER_ADMIN')")
	@PutMapping("/update/{id}")
	public ResponseEntity<ApiResponse<AppUserDto>> updateUser(@PathVariable UUID id, @RequestBody AppUserDto userDto,
			HttpServletRequest request) {
		long start = startTimer();
		AppUserDto updated = appUserService.updateUser(id, userDto);

		return ResponseEntity.ok(ApiResponse.success(updated, "User updated successfully", getTraceId(),
				request.getRequestURI(), getDuration(start), userDto));
	}

	// =================================================================
	// 🔹 DELETE
	// =================================================================
	/**
	 * Deletes an application user by UUID (soft delete handled in service layer).
	 *
	 * @param id      UUID of the user to delete
	 * @param request HTTP servlet request for trace and URL info
	 * @return ApiResponse containing boolean success status
	 */
	@PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_SUPER_ADMIN')")
	@DeleteMapping("/{id}")
	public ResponseEntity<ApiResponse<Boolean>> deleteUser(@PathVariable UUID id, HttpServletRequest request) {
		long start = startTimer();
		appUserService.deleteUser(id);

		return ResponseEntity.ok(ApiResponse.success(true, "User deleted successfully", getTraceId(),
				request.getRequestURI(), getDuration(start), id));
	}

	// =================================================================
	// 🔹 FETCH BY ID
	// =================================================================
	/**
	 * Retrieves an application user by UUID.
	 *
	 * @param id      UUID of the user to fetch
	 * @param request HTTP servlet request for trace and URL info
	 * @return ApiResponse containing the AppUserDto
	 */
	@PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_SUPER_ADMIN')")
	@GetMapping("/{id}")
	public ResponseEntity<ApiResponse<AppUserDto>> getUserById(@PathVariable UUID id, HttpServletRequest request) {
		long start = startTimer();
		AppUserDto userDto = appUserService.getUserById(id);

		return ResponseEntity.ok(ApiResponse.success(userDto, "User fetched successfully", getTraceId(),
				request.getRequestURI(), getDuration(start), id));
	}

	// =================================================================
	// 🔹 FETCH ALL
	// =================================================================
	/**
	 * Retrieves all application users.
	 *
	 * @param request HTTP servlet request for trace and URL info
	 * @return ApiResponse containing list of AppUserDto
	 */
	@PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_SUPER_ADMIN')")
	@GetMapping("/list")
	public ResponseEntity<ApiResponse<List<AppUserDto>>> getAllUsers(HttpServletRequest request) {
		long start = startTimer();
		List<AppUserDto> users = appUserService.getAllUsers();

		return ResponseEntity.ok(ApiResponse.success(users, "All users fetched successfully", getTraceId(),
				request.getRequestURI(), getDuration(start), null));
	}

}
