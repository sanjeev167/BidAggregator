package com.pxil.config.exceptions;

/**
 * NotFoundException — Exception thrown when a requested entity or resource
 * cannot be located in the system.
 *
 * <p>
 * This exception represents logical "not found" conditions, such as when a
 * database record, configuration, or identifier lookup yields no result.
 * </p>
 *
 * <h3>Usage</h3>
 * 
 * <pre>{@code
 * // Example: Throwing NotFoundException when entity not found
 * AppUser user = userRepository.findById(id).orElseThrow(() -> new NotFoundException("User not found with ID: " + id));
 * }</pre>
 *
 * <h3>Handling</h3>
 * <p>
 * Handled globally by {@link com.license.config.aop.GlobalExceptionHandler} and
 * converted into an {@code ErrorResponse} with an appropriate HTTP status
 * (typically 404 Not Found).
 * </p>
 *
 * <p>
 * <b>Author:</b> Sanjeev Kumar<br>
 * <b>Version:</b> 1.0<br>
 * <b>Since:</b> 14-Oct-2025
 * </p>
 */
public class NotFoundException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a new {@code NotFoundException} with the specified detail message.
	 *
	 * @param message the detail message explaining the cause of the exception
	 */
	public NotFoundException(String message) {
		super(message);
	}
}
