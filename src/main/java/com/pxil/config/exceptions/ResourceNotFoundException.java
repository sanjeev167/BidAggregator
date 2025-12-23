package com.pxil.config.exceptions;

/**
 * ResourceNotFoundException — Exception thrown when a specific resource or
 * entity requested by the client cannot be found in the system.
 *
 * <p>
 * This exception is a specialized form of {@link BusinessException} and
 * represents valid business scenarios where the requested resource does not
 * exist. For example, an entity lookup by ID or unique key that returns no
 * result.
 * </p>
 *
 * <h3>Usage</h3>
 * 
 * <pre>{@code
 * // Example: Throwing ResourceNotFoundException when entity not found
 * Project project = projectRepository.findById(projectId)
 * 		.orElseThrow(() -> new ResourceNotFoundException("Project not found with ID: " + projectId));
 * }</pre>
 *
 * <h3>Handling</h3>
 * <p>
 * Automatically handled by
 * {@link com.license.config.aop.GlobalExceptionHandler}, which converts it into
 * a standardized {@link com.pxil.config.exceptions.ErrorResponse} with HTTP
 * status 404 Not Found.
 * </p>
 *
 * <p>
 * <b>Author:</b> Sanjeev Kumar<br>
 * <b>Version:</b> 1.0<br>
 * <b>Since:</b> 14-Oct-2025
 * </p>
 */

public class ResourceNotFoundException extends BusinessException {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a new {@code ResourceNotFoundException} with the specified detail
	 * message.
	 *
	 * @param message the detail message explaining which resource was not found
	 */
	public ResourceNotFoundException(String message) {
		super(message);
	}
}
