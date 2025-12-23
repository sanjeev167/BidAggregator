package com.pxil.config.exceptions;

/**
 * Base class for all custom business-related exceptions in the application.
 *
 * <p>
 * This exception is used to represent violations of business rules or domain
 * constraints. It provides a unified hierarchy for application-specific
 * business logic errors and is typically handled by
 * {@link com.license.config.aop.GlobalExceptionHandler}, where it is translated
 * into standardized API error responses.
 * </p>
 *
 * <h3>Usage Example</h3>
 * 
 * <pre>{@code
 * if (!user.hasActiveLicense()) {
 * 	throw new BusinessException("User license has expired");
 * }
 * }</pre>
 *
 * <p>
 * <b>Author:</b> Sanjeev Kumar<br>
 * <b>Since:</b> 14-Oct-2025<br>
 * <b>Version:</b> 1.0
 * </p>
 */

public class BusinessException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a new {@code BusinessException} with the specified detail message.
	 *
	 * @param message the detail message
	 */
	public BusinessException(String message) {
		super(message);
	}

	/**
	 * Constructs a new {@code BusinessException} with the specified detail message
	 * and cause.
	 *
	 * @param message the detail message
	 * @param cause   the cause of this exception
	 */
	public BusinessException(String message, Throwable cause) {
		super(message, cause);
	}
}
