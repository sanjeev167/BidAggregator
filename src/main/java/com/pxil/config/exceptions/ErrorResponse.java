package com.pxil.config.exceptions;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.pxil.config.enums.ErrorCode;

/**
 * Unified model for representing structured error responses returned by all
 * REST endpoints through the
 * {@link com.license.config.aop.GlobalExceptionHandler}.
 *
 * <p>
 * This class defines a consistent format for conveying error information to
 * clients, including standardized error codes, contextual metadata, and full
 * traceability. It enables predictable and machine-readable error handling
 * across the application.
 * </p>
 *
 * <h3>Features</h3>
 * <ul>
 * <li>Standardized error codes using {@link ErrorCode}</li>
 * <li>Includes a unique {@code traceId} for distributed request
 * correlation</li>
 * <li>Provides contextual metadata such as request path, timestamp, and cause
 * details</li>
 * <li>Integrates cleanly with {@link com.license.config.ApiResponse}</li>
 * </ul>
 *
 * <h3>Example</h3>
 * 
 * <pre>{@code
 * throw new BusinessException("Invalid license key");
 *
 * // Returns a structured ErrorResponse:
 * // {
 * //   "timestamp": "2025-10-14T10:45:12",
 * //   "errorCode": "ERR-4001",
 * //   "message": "Invalid license key",
 * //   "details": "Key not found in database",
 * //   "path": "/api/license/validate",
 * //   "traceId": "a1b2c3d4"
 * // }
 * }</pre>
 *
 * <p>
 * <b>Author:</b> Sanjeev Kumar<br>
 * <b>Version:</b> 1.0<br>
 * <b>Since:</b> 14-Oct-2025
 * </p>
 */

public class ErrorResponse {

	private LocalDateTime timestamp;
	private String errorCode;
	@JsonIgnore
	private String message;
	private String details;
	@JsonIgnore
	private String path;
	@JsonIgnore
	private String traceId;

	/**
	 * Constructs a fully specified {@code ErrorResponse}.
	 *
	 * @param errorCode the machine-readable error code (e.g., {@code ERR-4001})
	 * @param message   the human-readable error message
	 * @param details   the detailed technical or contextual information
	 * @param path      the HTTP request URI that caused the error
	 * @param traceId   the unique correlation ID for tracing across systems
	 */
	public ErrorResponse(String errorCode, String message, String details, String path, String traceId) {
		this.timestamp = LocalDateTime.now();
		this.errorCode = errorCode;
		this.message = message;
		this.details = details;
		this.path = path;
		this.traceId = traceId;
	}

	/**
	 * Constructs a standardized {@code ErrorResponse} from a predefined
	 * {@link ErrorCode}.
	 *
	 * @param code    the predefined {@link ErrorCode}
	 * @param details the detailed message or stack trace info
	 * @param path    the HTTP request URI
	 * @param traceId the correlation ID for distributed tracing
	 */
	public ErrorResponse(ErrorCode code, String details, String path, String traceId) {
		this(code.code(), code.description(), details, path, traceId);
	}

	/**
	 * Creates an {@code ErrorResponse} based on a specific {@link ErrorCode} and an
	 * exception.
	 *
	 * @param code    the {@link ErrorCode} representing the error category
	 * @param ex      the exception that triggered this error
	 * @param path    the HTTP request path
	 * @param traceId the unique trace identifier
	 * @return a structured {@link ErrorResponse} instance
	 */
	public static ErrorResponse fromException(ErrorCode code, Exception ex, String path, String traceId) {
		String details = extractDetails(ex);
		return new ErrorResponse(code, details, path, traceId);
	}

	/**
	 * Creates a fallback response for unexpected or unclassified exceptions.
	 *
	 * @param ex      the unexpected exception
	 * @param path    the request URI where the exception occurred
	 * @param traceId the correlation ID for distributed tracing
	 * @return an {@link ErrorResponse} with a generic error code
	 */
	public static ErrorResponse unexpected(Exception ex, String path, String traceId) {
		String details = extractDetails(ex);
		return new ErrorResponse(ErrorCode.UNEXPECTED_ERROR, details, path, traceId);
	}

	/**
	 * Extracts a concise description from the given exception, including root cause
	 * messages.
	 *
	 * @param ex the exception to extract information from
	 * @return a concise message derived from the exception or a fallback text
	 */
	private static String extractDetails(Exception ex) {
		if (ex == null)
			return "Unknown error occurred";
		String message = ex.getMessage();
		if (message == null || message.isBlank())
			message = ex.toString();
		if (ex.getCause() != null && ex.getCause().getMessage() != null) {
			message += " | Root cause: " + ex.getCause().getMessage();
		}
		return message;
	}

	// Getters and Setters
	public LocalDateTime getTimestamp() {
		return timestamp;
	}

	public String getErrorCode() {
		return errorCode;
	}

	public String getMessage() {
		return message;
	}

	public String getDetails() {
		return details;
	}

	public String getPath() {
		return path;
	}

	public String getTraceId() {
		return traceId;
	}

	public void setTimestamp(LocalDateTime timestamp) {
		this.timestamp = timestamp;
	}

	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public void setDetails(String details) {
		this.details = details;
	}

	public void setPath(String path) {
		this.path = path;
	}

	public void setTraceId(String traceId) {
		this.traceId = traceId;
	}

	@Override
	public String toString() {
		return "ErrorResponse{" + "timestamp=" + timestamp + ", errorCode='" + errorCode + '\'' + ", message='"
				+ message + '\'' + ", details='" + details + '\'' + ", path='" + path + '\'' + ", traceId='" + traceId
				+ '\'' + '}';
	}
}
