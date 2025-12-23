package com.pxil.config.aop;

import java.util.UUID;
import java.util.stream.Collectors;

import org.slf4j.MDC;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.pxil.config.ApiResponse;
import com.pxil.config.enums.ErrorCode;
import com.pxil.config.exceptions.BusinessException;
import com.pxil.config.exceptions.DatabaseException;
import com.pxil.config.exceptions.ErrorResponse;
import com.pxil.config.exceptions.ResourceNotFoundException;
import com.pxil.config.exceptions.ValidationException;

import jakarta.servlet.http.HttpServletRequest;

/**
 * GLOBAL EXCEPTION HANDLER
 *
 * <h2>Purpose</h2>
 * <p>
 * Centralized exception handling layer for the entire application.
 * This class intercepts all exceptions thrown by REST controllers and
 * converts them into a consistent, structured API error response.
 * </p>
 *
 * <h2>Why This Exists</h2>
 * <ul>
 *   <li>Prevents leaking stack traces or internal errors to clients</li>
 *   <li>Ensures uniform HTTP status codes and error payloads</li>
 *   <li>Standardizes error handling across all modules</li>
 *   <li>Provides traceId-based observability for debugging and support</li>
 * </ul>
 *
 * <h2>Error Response Model</h2>
 * <p>All errors are returned using:</p>
 * <ul>
 *   <li>{@link ApiResponse}</li>
 *   <li>{@link ErrorResponse}</li>
 *   <li>{@link ErrorCode}</li>
 * </ul>
 *
 * <h2>Traceability</h2>
 * <p>
 * Each error response includes a traceId sourced from MDC.
 * If missing, a new UUID is generated to allow log correlation
 * across filters, services, and downstream systems.
 * </p>
 *
 * <h2>Scope</h2>
 * <ul>
 *   <li>Validation and request binding errors</li>
 *   <li>Business and domain rule violations</li>
 *   <li>Security and authentication failures</li>
 *   <li>Database and optimistic locking issues</li>
 *   <li>Network, I/O, and serialization failures</li>
 *   <li>Unexpected runtime exceptions</li>
 * </ul>
 *
 * <h2>Design Principles</h2>
 * <ul>
 *   <li>No controller contains try/catch blocks</li>
 *   <li>No exception handling logic in services</li>
 *   <li>Single source of truth for HTTP error mapping</li>
 * </ul>
 *
 * Author : Sanjeev Kumar  
 * Since  : 14-Dec-2025  
 * Layer  : API / AOP / Exception Handling
 */

@RestControllerAdvice
public class GlobalExceptionHandler {

	/**
	 * Retrieves the current traceId from MDC.
	 * <p>
	 * If not present (e.g., exception occurs before filter execution),
	 * a new UUID is generated to preserve traceability.
	 *
	 * @return traceId used for logging and response correlation
	 */
	private String getTraceId() {
		String traceId = MDC.get("traceId");
		return (traceId != null) ? traceId : UUID.randomUUID().toString();
	}

	// ===============================================================================================
	// CUSTOM DOMAIN & BUSINESS EXCEPTIONS
	// ===============================================================================================

	/** Handles validation failures raised explicitly by application logic */
	@ExceptionHandler(ValidationException.class)
	public ResponseEntity<ApiResponse<ErrorResponse>> handleValidationException(
			ValidationException ex, HttpServletRequest request) {

		return buildResponse(ErrorCode.VALIDATION_ERROR, ex, request, HttpStatus.BAD_REQUEST);
	}

	/** Handles entity/resource not found scenarios */
	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ApiResponse<ErrorResponse>> handleResourceNotFound(
			ResourceNotFoundException ex, HttpServletRequest request) {

		return buildResponse(ErrorCode.RESOURCE_NOT_FOUND, ex, request, HttpStatus.NOT_FOUND);
	}

	/** Handles database-specific business failures */
	@ExceptionHandler(DatabaseException.class)
	public ResponseEntity<ApiResponse<ErrorResponse>> handleDatabaseError(
			DatabaseException ex, HttpServletRequest request) {

		return buildResponse(ErrorCode.DATABASE_ERROR, ex, request, HttpStatus.INTERNAL_SERVER_ERROR);
	}

	/** Handles business rule violations */
	@ExceptionHandler(BusinessException.class)
	public ResponseEntity<ApiResponse<ErrorResponse>> handleBusinessRuleViolation(
			BusinessException ex, HttpServletRequest request) {

		return buildResponse(ErrorCode.BUSINESS_RULE_VIOLATION, ex, request,
				HttpStatus.UNPROCESSABLE_ENTITY);
	}

	// ===============================================================================================
	// SPRING VALIDATION & REQUEST BINDING ERRORS
	// ===============================================================================================

	/**
	 * Handles @Valid / @Validated bean validation errors.
	 * Aggregates all field-level validation messages into a single response.
	 */
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiResponse<ErrorResponse>> handleSpringValidation(
			MethodArgumentNotValidException ex, HttpServletRequest request) {

		String traceId = getTraceId();

		// Collect all field validation errors into a readable string
		String details = ex.getBindingResult()
				.getFieldErrors()
				.stream()
				.map(err -> err.getField() + ": " + err.getDefaultMessage())
				.collect(Collectors.joining(", "));

		ErrorResponse error = new ErrorResponse(
				ErrorCode.VALIDATION_ERROR,
				details,
				request.getRequestURI(),
				traceId
		);

		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
				.body(ApiResponse.error(error, traceId, request.getRequestURI(), 0L, null));
	}

	/** Handles request parameter type mismatch (e.g., UUID expected but string provided) */
	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<ApiResponse<ErrorResponse>> handleTypeMismatch(
			MethodArgumentTypeMismatchException ex, HttpServletRequest request) {

		return buildResponse(ErrorCode.TYPE_MISMATCH, ex, request, HttpStatus.BAD_REQUEST);
	}

	/** Handles missing required request parameters */
	@ExceptionHandler(MissingServletRequestParameterException.class)
	public ResponseEntity<ApiResponse<ErrorResponse>> handleMissingParam(
			MissingServletRequestParameterException ex, HttpServletRequest request) {

		return buildResponse(ErrorCode.MISSING_PARAMETER, ex, request, HttpStatus.BAD_REQUEST);
	}

	/** Handles malformed JSON or unreadable request bodies */
	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ApiResponse<ErrorResponse>> handleInvalidJson(
			HttpMessageNotReadableException ex, HttpServletRequest request) {

		return buildResponse(ErrorCode.INVALID_REQUEST_BODY, ex, request, HttpStatus.BAD_REQUEST);
	}

	/** Handles multipart/file upload size violations */
	@ExceptionHandler(MaxUploadSizeExceededException.class)
	public ResponseEntity<ApiResponse<ErrorResponse>> handleLargePayload(
			MaxUploadSizeExceededException ex, HttpServletRequest request) {

		return buildResponse(ErrorCode.PAYLOAD_TOO_LARGE, ex, request,
				HttpStatus.PAYLOAD_TOO_LARGE);
	}

	// ===============================================================================================
	// SECURITY & AUTHORIZATION ERRORS
	// ===============================================================================================

	/** Handles invalid credentials during authentication */
	@ExceptionHandler(BadCredentialsException.class)
	public ResponseEntity<ApiResponse<ErrorResponse>> handleBadCredentials(
			BadCredentialsException ex, HttpServletRequest request) {

		return buildResponse(ErrorCode.UNAUTHORIZED, ex, request, HttpStatus.UNAUTHORIZED);
	}

	/** Handles access denial due to insufficient privileges */
	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<ApiResponse<ErrorResponse>> handleAccessDenied(
			AccessDeniedException ex, HttpServletRequest request) {

		return buildResponse(ErrorCode.FORBIDDEN, ex, request, HttpStatus.FORBIDDEN);
	}

	// ===============================================================================================
	// INFRASTRUCTURE, NETWORK & PERSISTENCE ERRORS
	// ===============================================================================================

	/** Handles network connectivity failures */
	@ExceptionHandler({ java.net.ConnectException.class, java.net.UnknownHostException.class })
	public ResponseEntity<ApiResponse<ErrorResponse>> handleNetworkFailures(
			Exception ex, HttpServletRequest request) {

		return buildResponse(ErrorCode.NETWORK_FAILURE, ex, request, HttpStatus.BAD_GATEWAY);
	}

	/** Handles optimistic locking failures during concurrent updates */
	@ExceptionHandler(ObjectOptimisticLockingFailureException.class)
	public ResponseEntity<ApiResponse<ErrorResponse>> handleOptimisticLockFailure(
			ObjectOptimisticLockingFailureException ex, HttpServletRequest request) {

		return buildResponse(ErrorCode.OPTIMISTIC_LOCK_FAILURE, ex, request, HttpStatus.CONFLICT);
	}

	/** Handles unique constraint and integrity violations */
	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<ApiResponse<ErrorResponse>> handleDuplicateOrIntegrityViolation(
			DataIntegrityViolationException ex, HttpServletRequest request) {

		return buildResponse(ErrorCode.DUPLICATE_RESOURCE, ex, request, HttpStatus.CONFLICT);
	}

	/** Handles failures from downstream/external REST calls */
	@ExceptionHandler(RestClientException.class)
	public ResponseEntity<ApiResponse<ErrorResponse>> handleExternalApiError(
			RestClientException ex, HttpServletRequest request) {

		return buildResponse(ErrorCode.EXTERNAL_API_ERROR, ex, request, HttpStatus.BAD_GATEWAY);
	}

	/** Handles misconfiguration or illegal application states */
	@ExceptionHandler(IllegalStateException.class)
	public ResponseEntity<ApiResponse<ErrorResponse>> handleConfigurationError(
			IllegalStateException ex, HttpServletRequest request) {

		return buildResponse(ErrorCode.CONFIGURATION_ERROR, ex, request,
				HttpStatus.INTERNAL_SERVER_ERROR);
	}

	/** Handles I/O and JSON serialization/deserialization errors */
	@ExceptionHandler({ java.io.IOException.class, JsonProcessingException.class })
	public ResponseEntity<ApiResponse<ErrorResponse>> handleIOOrSerialization(
			Exception ex, HttpServletRequest request) {

		return buildResponse(ErrorCode.IO_ERROR, ex, request,
				HttpStatus.INTERNAL_SERVER_ERROR);
	}

	// ===============================================================================================
	// FALLBACK / UNEXPECTED ERRORS
	// ===============================================================================================

	/** Catches all unhandled runtime exceptions */
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiResponse<ErrorResponse>> handleUnexpected(
			Exception ex, HttpServletRequest request) {

		return buildResponse(ErrorCode.UNEXPECTED_ERROR, ex, request,
				HttpStatus.INTERNAL_SERVER_ERROR);
	}

	// ===============================================================================================
	// PRIVATE HELPER
	// ===============================================================================================

	/**
	 * Builds a standardized API error response.
	 * <p>
	 * This method ensures that all exception handlers return
	 * a uniform response structure with:
	 * </p>
	 * <ul>
	 *   <li>ErrorCode</li>
	 *   <li>HTTP status</li>
	 *   <li>traceId</li>
	 *   <li>request path</li>
	 * </ul>
	 */
	private ResponseEntity<ApiResponse<ErrorResponse>> buildResponse(
			ErrorCode code,
			Exception ex,
			HttpServletRequest request,
			HttpStatus status) {

		String traceId = getTraceId();

		ErrorResponse error = ErrorResponse.fromException(
				code,
				ex,
				request.getRequestURI(),
				traceId
		);

		return ResponseEntity.status(status)
				.body(ApiResponse.error(error, traceId, request.getRequestURI(), 0L, null));
	}
}
