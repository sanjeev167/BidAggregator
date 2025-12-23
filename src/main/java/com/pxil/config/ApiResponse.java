package com.pxil.config;

import java.time.LocalDateTime;

import com.pxil.config.enums.ErrorCode;
import com.pxil.config.exceptions.ErrorResponse;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * CLASS: ApiResponse<T>
 *
 * MODULE:
 * BillAggregator – Backend Services
 *
 * PURPOSE:
 * Serves as the single, standardized REST response envelope for all API
 * endpoints across the BillAggregator backend ecosystem.
 *
 * This wrapper guarantees a consistent JSON response contract for:
 *   • Successful controller responses
 *   • Validation and business rule failures
 *   • Authentication / authorization errors
 *   • System and unexpected exceptions
 *
 * WHY THIS CLASS EXISTS:
 * - Prevents inconsistent ad-hoc API responses
 * - Simplifies frontend parsing and error handling
 * - Enables predictable observability and tracing
 * - Allows future response evolution without breaking clients
 *
 * CORE DESIGN PRINCIPLES:
 * - Uniform structure for SUCCESS and ERROR responses
 * - Machine-Readable {@link ErrorCode} for client-side branching
 * - Human-Readable messages for UI display
 * - Distributed tracing via traceId
 * - Performance visibility via processingTimeMs
 * - Optional request payload echoing for diagnostics
 *
 * ARCHITECTURAL INTEGRATION:
 * - Controllers return {@code ApiResponse<T>} directly
 * - {@code GlobalExceptionHandler} constructs ERROR responses
 * - traceId is injected at filter/interceptor level
 * - LoggingAspect correlates logs using the same traceId
 *
 * SAMPLE SUCCESS RESPONSE:
 * {
 *   "status": "SUCCESS",
 *   "message": "Bills fetched successfully",
 *   "data": {...},
 *   "traceId": "a1b2c3",
 *   "timestamp": "2025-12-13T12:10:00",
 *   "processingTimeMs": 48
 * }
 *
 * SAMPLE ERROR RESPONSE:
 * {
 *   "status": "ERROR",
 *   "message": "Invalid bill identifier",
 *   "errorCode": "BILL-404",
 *   "error": {...},
 *   "traceId": "x9y8z7",
 *   "timestamp": "2025-12-13T12:10:02"
 * }
 *
 * DEVELOPER GUIDELINES:
 * - Always return ApiResponse from controllers
 * - Never expose raw entities or primitives
 * - Use {@link #success(Object, String, String, String, long, Object)} for success
 * - Use {@link #error(ErrorResponse, String, String, long, Object)} for failures
 * - traceId must be generated upstream (filter/interceptor)
 *
 * AUTHORING INFORMATION:
 * Author  : Sanjeev Kumar
 * Version : 1.1
 * Since   : 14-Oct-2025
 *
 * @param <T> Type of the successful response payload
 */
@Getter
@Setter
@ToString
public class ApiResponse<T> {

    /** Indicates overall outcome: SUCCESS or ERROR */
    private String status;

    /** Human-readable message for UI or client consumption */
    private String message;

    /** Payload returned on successful execution */
    private T data;

    /** Distributed tracing identifier */
    private String traceId;

    /** Timestamp when response object was created */
    private LocalDateTime timestamp;

    /** API endpoint URL that produced this response */
    private String requestUrl;

    /** Total request processing time in milliseconds */
    private long processingTimeMs;

    /** Optional copy of request payload (for diagnostics/audits) */
    private Object requestPayload;

    /** Detailed error structure for failure scenarios */
    private ErrorResponse error;

    /** Enum-based standardized error code */
    private ErrorCode errorCode;

    /**
     * Default constructor.
     * Initializes the response timestamp at creation time.
     */
    public ApiResponse() {
        this.timestamp = LocalDateTime.now();
    }

    /**
     * Factory method for building SUCCESS responses.
     *
     * @param data           business payload
     * @param message        human-readable message
     * @param traceId        distributed trace identifier
     * @param requestUrl     invoked API endpoint
     * @param duration       processing duration in milliseconds
     * @param requestPayload optional request payload
     * @param <T>            payload type
     * @return populated ApiResponse instance
     */
    public static <T> ApiResponse<T> success(
            T data,
            String message,
            String traceId,
            String requestUrl,
            long duration,
            Object requestPayload) {

        ApiResponse<T> response = new ApiResponse<>();
        response.setStatus("SUCCESS");
        response.setMessage(message);
        response.setData(data);
        response.setTraceId(traceId);
        response.setRequestUrl(requestUrl);
        response.setProcessingTimeMs(duration);
        response.setRequestPayload(requestPayload);
        return response;
    }

    /**
     * Factory method for building ERROR responses.
     *
     * @param error          standardized error details
     * @param traceId        distributed trace identifier
     * @param requestUrl     invoked API endpoint
     * @param duration       processing duration in milliseconds
     * @param requestPayload optional request payload
     * @param <T>            generic type (typically unused for errors)
     * @return populated ApiResponse instance
     */
    public static <T> ApiResponse<T> error(
            ErrorResponse error,
            String traceId,
            String requestUrl,
            long duration,
            Object requestPayload) {

        ApiResponse<T> response = new ApiResponse<>();
        response.setStatus("ERROR");
        response.setMessage(error.getMessage());
        response.setError(error);
        response.setTraceId(traceId);
        response.setRequestUrl(requestUrl);
        response.setProcessingTimeMs(duration);
        response.setRequestPayload(requestPayload);

        // Safely map string-based error code to enum if available
        if (error.getErrorCode() != null) {
            try {
                response.setErrorCode(ErrorCode.fromCode(error.getErrorCode()));
            } catch (IllegalArgumentException ignored) {
                // Unknown or unmapped error code – enum remains null by design
                response.setErrorCode(null);
            }
        }

        return response;
    }

    // -------------------------------- GETTERS & SETTERS --------------------------------
}
