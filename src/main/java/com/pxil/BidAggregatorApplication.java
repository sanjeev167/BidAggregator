package com.pxil;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * CLASS: BidAggregatorApplication
 *
 * Purpose:
 * --------
 * Entry point for the BidAggregator backend application.
 *
 * Responsibilities:
 * -----------------
 * - Bootstraps the Spring Boot context
 * - Initializes all components, beans, and modules
 * - Enables auto-configuration and component scanning
 *
 * Observability / Performance:
 * ----------------------------
 * Captures the application start timestamp in {@link #BOOT_START}.
 * Useful for:
 *   - Measuring boot duration
 *   - Logging and diagnostics
 *   - Correlating with traceId and request logs
 *
 * Usage:
 * ------
 * Standard Spring Boot execution:
 *   java -jar bid-aggregator.jar
 *
 * Authoring Information:
 * ---------------------
 * Author  : Sanjeev Kumar
 * Version : 1.0
 * Since   : 14-Dec-2025
 */

@SpringBootApplication
public class BidAggregatorApplication {

    /** Timestamp when the application boot process started (milliseconds since epoch). */
    public static final long BOOT_START = System.currentTimeMillis();

    /**
     * Main entry point of the application.
     * Invokes Spring Boot to bootstrap the application context.
     *
     * @param args command-line arguments passed during startup
     */
    public static void main(String[] args) {
        SpringApplication.run(BidAggregatorApplication.class, args);
    }
}
