package com.pxil.config.exceptions;

/**
 * ValidationException — Thrown when request data or input parameters fail to
 * meet validation rules or business constraints.
 *
 * <p>
 * This exception is a specialized form of {@link BusinessException} and
 * represents predictable, user-correctable errors, such as:
 * </p>
 *
 * <ul>
 * <li>Missing or invalid request parameters</li>
 * <li>Constraint violations in DTO or entity validation</li>
 * <li>Incorrect data format or range</li>
 * </ul>
 *
 * <h3>Usage</h3>
 * 
 * <pre>{@code
 * if (user.getEmail() == null) {
 * 	throw new ValidationException("Email address is required");
 * }
 * }</pre>
 *
 * <h3>Handling</h3>
 * <p>
 * Automatically handled by
 * {@link com.license.config.aop.GlobalExceptionHandler}, which maps it to a
 * standardized {@link com.pxil.config.exceptions.ErrorResponse} with HTTP
 * status 400 Bad Request.
 * </p>
 *
 * <p>
 * <b>Author:</b> Sanjeev Kumar<br>
 * <b>Version:</b> 1.0<br>
 * <b>Since:</b> 14-Oct-2025
 * </p>
 */

public class ValidationException extends BusinessException {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a new {@code ValidationException} with the specified detail
	 * message.
	 *
	 * @param message the validation error message describing the failure
	 */
	public ValidationException(String message) {
		super(message);
	}
}
