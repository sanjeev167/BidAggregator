package com.pxil.config.exceptions;

/**
 * ServiceException — Represents generic service-layer failures within the
 * application.
 *
 * <p>
 * This exception is typically thrown from the service layer when an unexpected
 * condition occurs that is not related to user input or business validation,
 * but rather a logical or infrastructural issue, such as:
 * </p>
 *
 * <ul>
 * <li>Failed third-party API invocation</li>
 * <li>Unexpected runtime exception during business processing</li>
 * <li>Dependency or system-level failure (e.g., message broker, cache)</li>
 * </ul>
 *
 * <h3>Usage</h3>
 * 
 * <pre>{@code
 * try {
 * 	externalClient.call();
 * } catch (IOException ex) {
 * 	throw new ServiceException("External API call failed", ex);
 * }
 * }</pre>
 *
 * <h3>Handling</h3>
 * <p>
 * Automatically handled by
 * {@link com.license.config.aop.GlobalExceptionHandler}, which maps it to a
 * standardized {@link com.pxil.config.exceptions.ErrorResponse} with HTTP
 * status 500 Internal Server Error.
 * </p>
 *
 * <p>
 * <b>Author:</b> Sanjeev Kumar<br>
 * <b>Version:</b> 1.0<br>
 * <b>Since:</b> 14-Oct-2025
 * </p>
 */

public class ServiceException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a new {@code ServiceException} with the specified detail message.
	 *
	 * @param message the detail message describing the service error
	 */
	public ServiceException(String message) {
		super(message);
	}

	/**
	 * Constructs a new {@code ServiceException} with the specified detail message
	 * and cause.
	 *
	 * @param message the detail message describing the service error
	 * @param cause   the cause of this exception (used for error chaining)
	 */
	public ServiceException(String message, Throwable cause) {
		super(message, cause);
	}
}
