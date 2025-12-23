package com.pxil.config.enums;

import java.util.Arrays;

/**
 * ENUM: ErrorCode
 *
 * <h1>Standardized Error Codes for BidAggregator API</h1>
 *
 * <p>
 * Provides a centralized and machine-readable set of error codes representing
 * all known error scenarios across the API. Each enum constant maps a unique
 * code (e.g., "ERR-4001") to a human-readable description suitable for logs,
 * responses, or frontend display.
 * </p>
 *
 * <h2>Application</h2>
 * <p>
 * BidAggregator – Backend Services.
 * </p>
 *
 * <h2>Purpose</h2>
 * <ul>
 * <li>Define a standardized set of error codes for consistent API
 * responses.</li>
 * <li>Facilitate error handling in
 * {@link com.pxil.config.exceptions.ApiException} and
 * {@link com.pxil.config.ApiResponse}.</li>
 * <li>Enable machine-readable codes for frontend or inter-service
 * processing.</li>
 * <li>Provide utility method {@link #fromCode(String)} for reverse lookup.</li>
 * </ul>
 *
 * <h2>Key Features</h2>
 * <ul>
 * <li>Centralized definition of all error codes and descriptions.</li>
 * <li>Categorized by domain (client errors, security errors, server
 * errors).</li>
 * <li>Reverse lookup available via {@link #fromCode(String)}.</li>
 * <li>Human-readable descriptions for logging and debugging.</li>
 * </ul>
 *
 * <h2>Categories</h2>
 * <ul>
 * <li>4xx — Client / Request Errors</li>
 * <li>4xx — Security and Access Errors</li>
 * <li>5xx — Server / Application Errors</li>
 * <li>5xx — Unexpected or Fallback Errors</li>
 * </ul>
 *
 * <h2>Authoring Information</h2>
 * <ul>
 * <li>Author: Sanjeev Kumar</li>
 * <li>Version: 1.1</li>
 * <li>Since: 14-Oct-2025</li>
 * </ul>
 */

public enum ErrorCode {

	// ===============================================================================================
	// 🔹 4xx — CLIENT / REQUEST ERRORS
	// ===============================================================================================
	VALIDATION_ERROR("ERR-4001", "Validation failed for one or more fields."),
	TYPE_MISMATCH("ERR-4002", "Invalid parameter type or format."),
	MISSING_PARAMETER("ERR-4003", "Required request parameter is missing."),
	INVALID_REQUEST_BODY("ERR-4004", "Malformed or invalid JSON in request body."),
	PAYLOAD_TOO_LARGE("ERR-4130", "Request payload too large."),
	RESOURCE_NOT_FOUND("ERR-4040", "Requested resource not found."),
	DUPLICATE_RESOURCE("ERR-4090", "Resource already exists or violates uniqueness constraint."),
	BUSINESS_RULE_VIOLATION("ERR-4220", "Business rule or domain constraint violated."),
	UNSUPPORTED_MEDIA_TYPE("ERR-4150", "Unsupported request media type."),
	METHOD_NOT_ALLOWED("ERR-4050", "HTTP method not supported for this endpoint."),

	// ===============================================================================================
	// 🔹 4xx — SECURITY & ACCESS ERRORS
	// ===============================================================================================
	UNAUTHORIZED("ERR-4010", "Authentication required or token missing."),
	TOKEN_EXPIRED("ERR-4011", "Authentication token has expired."),
	INVALID_TOKEN("ERR-4012", "Invalid or tampered authentication token."),
	SESSION_EXPIRED("ERR-4013", "User session has expired due to inactivity."),
	FORBIDDEN("ERR-4030", "Access denied. You do not have permission to perform this action."),

	// ===============================================================================================
	// 🔹 5xx — SERVER / APPLICATION ERRORS
	// ===============================================================================================
	DATABASE_ERROR("ERR-5001", "Database operation failed."),
	DATA_INTEGRITY_VIOLATION("ERR-5002", "Data integrity violation detected."),
	OPTIMISTIC_LOCK_FAILURE("ERR-5003", "Concurrent modification or optimistic locking failure."),
	EXTERNAL_API_ERROR("ERR-5020", "External system or API call failed."),
	SERVICE_UNAVAILABLE("ERR-5030", "Service temporarily unavailable."),
	TIMEOUT_ERROR("ERR-5040", "Operation timed out."),
	NETWORK_FAILURE("ERR-5041", "Network connection failure or unreachable host."),
	MESSAGE_BROKER_ERROR("ERR-5050", "Message broker or Kafka operation failed."),
	KAFKA_PUBLISH_ERROR("ERR-5051", "Error while publishing message to Kafka."),
	FILE_STORAGE_ERROR("ERR-5060", "File storage or S3 operation failed."),
	S3_ACCESS_DENIED("ERR-5061", "Access denied while performing S3 operation."),
	IO_ERROR("ERR-5070", "Input/output operation failed."),
	SERIALIZATION_ERROR("ERR-5071", "Serialization or deserialization error occurred."),
	CONFIGURATION_ERROR("ERR-5080", "Server configuration or environment issue."),

	// ===============================================================================================
	// 🔹 5xx — UNEXPECTED OR FALLBACK ERRORS
	// ===============================================================================================
	UNEXPECTED_ERROR("ERR-5000", "Unexpected server-side error."),
	UNKNOWN_ERROR("ERR-5999", "Unknown or unhandled error occurred.");

	// ===============================================================================================
	// 🔹 INSTANCE VARIABLES
	// ===============================================================================================
	private final String code; // Machine-readable code (ERR-XXXX)
	private final String description; // Human-readable description

	// ===============================================================================================
	// 🔹 CONSTRUCTOR
	// ===============================================================================================
	/**
	 * Constructs an ErrorCode with the specified machine code and description.
	 *
	 * @param code        Machine-readable code (e.g., ERR-4001)
	 * @param description Human-readable description
	 */
	ErrorCode(String code, String description) {
		this.code = code;
		this.description = description;
	}

	// ===============================================================================================
	// 🔹 ACCESSORS
	// ===============================================================================================
	/**
	 * Returns the machine-readable code of this error.
	 *
	 * @return code string (ERR-XXXX)
	 */
	public String code() {
		return code;
	}

	/**
	 * Returns the human-readable description of this error.
	 *
	 * @return description string
	 */
	public String description() {
		return description;
	}

	// ===============================================================================================
	// 🔹 OVERRIDES
	// ===============================================================================================
	@Override
	public String toString() {
		return code + " : " + description;
	}

	// ===============================================================================================
	// 🔹 STATIC LOOKUP METHOD
	// ===============================================================================================
	/**
	 * Returns the {@link ErrorCode} corresponding to the given machine-readable
	 * code.
	 *
	 * <p>
	 * Performs a case-insensitive lookup. Returns {@code null} if the code is not
	 * recognized. Can be used in error mapping, logging, or API responses.
	 * </p>
	 *
	 * @param code Machine-readable code to search for
	 * @return Matching {@link ErrorCode} or {@code null} if not found
	 */
	public static ErrorCode fromCode(String code) {
		return Arrays.stream(values()).filter(e -> e.code.equalsIgnoreCase(code)).findFirst().orElse(null);
	}
}
