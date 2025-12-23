package com.pxil.ctrl.base;

import org.slf4j.MDC;

/**
 * BaseController
 *
 * Provides foundational utilities for all REST controllers in the BidAggregator
 * API, including distributed trace ID retrieval and execution timing helpers.
 *
 * Responsibilities: - Retrieve trace ID for distributed logging and request
 * correlation. - Provide timer helpers to measure method execution durations. -
 * Reduce boilerplate code for derived controllers.
 *
 * All API controllers should extend this base class to inherit consistent
 * tracing and performance measurement functionality.
 *
 * Author: Sanjeev Kumar Version: 1.0 Since: 14-Oct-2025
 */
public abstract class BaseController {

	/**
	 * Retrieves the current request trace ID from the MDC context.
	 *
	 * If no trace ID is present, a new UUID is generated to ensure every request
	 * has a unique identifier for distributed logging.
	 *
	 * @return the current trace ID or a newly generated UUID
	 */
	protected String getTraceId() {
		String traceId = MDC.get("traceId");
		return (traceId != null) ? traceId : java.util.UUID.randomUUID().toString();
	}

	/**
	 * Returns the current system time in milliseconds.
	 *
	 * Typically used to mark the start of an execution timer for measuring request
	 * or method processing duration.
	 *
	 * @return current time in milliseconds
	 */
	protected long startTimer() {
		return System.currentTimeMillis();
	}

	/**
	 * Calculates the elapsed duration since the provided start time.
	 *
	 * @param startTime the start time in milliseconds obtained from
	 *                  {@link #startTimer()}
	 * @return elapsed time in milliseconds
	 */
	protected long getDuration(long startTime) {
		return System.currentTimeMillis() - startTime;
	}
}
