package com.pxil.config.exceptions;

/**
 * Exception type representing failures encountered during database operations.
 *
 * <p>
 * This class extends {@link BusinessException} and is used to signal errors
 * such as database connectivity issues, query execution failures, transaction
 * problems, or other persistence-layer disruptions. It provides a unified
 * exception type for consistent handling of database-related errors across the
 * application.
 * </p>
 *
 * <h3>Typical Usage Example</h3>
 * 
 * <pre>{@code
 * try {
 * 	repository.save(entity);
 * } catch (DataAccessException ex) {
 * 	throw new DatabaseException("Failed to save entity", ex);
 * }
 * }</pre>
 *
 * <p>
 * <b>Author:</b> Sanjeev Kumar<br>
 * <b>Since:</b> 14-Oct-2025<br>
 * <b>Version:</b> 1.0
 * </p>
 */

public class DatabaseException extends BusinessException {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a new {@code DatabaseException} with the specified detail message
	 * and cause.
	 *
	 * @param message the detail message explaining the reason for the exception
	 * @param cause   the underlying cause of this exception
	 */
	public DatabaseException(String message, Throwable cause) {
		super(message, cause);
	}
}
