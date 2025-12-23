package com.pxil.config.exceptions;

/**
 * IllegalOperationException
 *
 * <p>
 * Thrown to indicate that a requested operation is not allowed or violates
 * defined business rules or system constraints. This exception is typically
 * used to block destructive or unauthorized actions — such as deleting critical
 * system users (e.g., super users) or performing restricted state transitions.
 * </p>
 *
 * <h3>Purpose</h3>
 * <ul>
 * <li>Prevents execution of logically or administratively invalid
 * operations.</li>
 * <li>Enforces domain-level integrity rules (e.g., immutable entities,
 * protected records).</li>
 * <li>Ensures consistent exception handling for forbidden actions.</li>
 * </ul>
 *
 * <h3>Usage Example</h3>
 * 
 * <pre>{@code
 * if (user.isSuperUser()) {
 * 	throw new IllegalOperationException("Super user cannot be deleted.");
 * }
 * }</pre>
 *
 * <h3>Technical Notes</h3>
 * <ul>
 * <li>Extends {@link RuntimeException} to allow unchecked propagation.</li>
 * <li>Handled globally by {@code GlobalExceptionHandler} for API-friendly
 * responses.</li>
 * </ul>
 *
 * <p>
 * <b>Author:</b> Sanjeev Kumar<br>
 * <b>Since:</b> 06-Nov-2025
 * </p>
 */

public class IllegalOperationException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a new {@code IllegalOperationException} with the specified detail
	 * message.
	 *
	 * @param message the detail message explaining the reason for the restriction
	 */
	public IllegalOperationException(String message) {
		super(message);
	}
}
