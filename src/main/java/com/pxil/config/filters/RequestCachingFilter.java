package com.pxil.config.filters;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * RequestCachingFilter
 *
 * <p>
 * Wraps incoming {@link HttpServletRequest} instances with
 * {@link ContentCachingRequestWrapper} so that the request body can be read
 * multiple times safely.
 * </p>
 *
 * <h3>Purpose</h3>
 * <ul>
 * <li>Servlet request input streams can normally be read only once.</li>
 * <li>Downstream filters (e.g., Encryption, Logging, Auditing) may need access
 * to the request body.</li>
 * <li>Ensures the body is cached early and remains available.</li>
 * </ul>
 *
 * <h3>Execution Order</h3>
 * <ul>
 * <li>Runs at {@link Ordered#HIGHEST_PRECEDENCE}</li>
 * <li>Ensures all subsequent filters/controllers receive a wrapped request</li>
 * </ul>
 *
 * <h3>Logging Behavior</h3>
 * <ul>
 * <li>Logs request URI, HTTP method, and body at DEBUG level</li>
 * <li>Logging happens after request processing to ensure the body has been
 * fully consumed</li>
 * </ul>
 *
 * <h3>Important Notes</h3>
 * <ul>
 * <li>Must never modify the request body</li>
 * <li>Intended strictly for caching, inspection, and logging</li>
 * <li>Safe for JSON and non-JSON payloads</li>
 * </ul>
 *
 * <p>
 * <b>Author:</b> Sanjeev Kumar<br>
 * <b>Since:</b> 12-Dec-2025<br>
 * <b>Version:</b> 1.1
 * </p>
 */

@Component
public class RequestCachingFilter extends OncePerRequestFilter implements Ordered {

	private static final Logger logger = LoggerFactory.getLogger(RequestCachingFilter.class);

	/**
	 * Ensures this filter runs before all other filters.
	 * <p>
	 * This is critical because downstream filters may attempt to read the request
	 * body.
	 * </p>
	 */
	@Override
	public int getOrder() {
		return Ordered.HIGHEST_PRECEDENCE;
	}

	/**
	 * Wraps the incoming {@link HttpServletRequest} in a
	 * {@link ContentCachingRequestWrapper} if it is not already wrapped.
	 *
	 * <p>
	 * After the filter chain completes, the cached request body is logged (DEBUG
	 * level only).
	 * </p>
	 *
	 * @param request     incoming HTTP request
	 * @param response    HTTP response
	 * @param filterChain remaining filter chain
	 *
	 * @throws ServletException if servlet processing fails
	 * @throws IOException      if request I/O fails
	 */
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		// Wrap the request only once to avoid nested wrappers
		ContentCachingRequestWrapper wrappedRequest = request instanceof ContentCachingRequestWrapper
				? (ContentCachingRequestWrapper) request
				: new ContentCachingRequestWrapper(request, 1024 * 1024); // 1 MB max payload

		try {
			// Continue filter execution with the wrapped request
			filterChain.doFilter(wrappedRequest, response);
		} finally {
			// Retrieve cached request body AFTER request processing
			byte[] buf = wrappedRequest.getContentAsByteArray();

			if (buf.length > 0) {
				// Convert cached bytes into readable UTF-8 string
				String body = new String(buf, StandardCharsets.UTF_8);

				// Debug-level logging to avoid leaking payloads in production logs
				logger.debug("Request URI: {} | Method: {} | Body: {}", request.getRequestURI(), request.getMethod(),
						body);
			}
		}
	}
}
