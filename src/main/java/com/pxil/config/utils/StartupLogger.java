package com.pxil.config.utils;

import java.time.Duration;
import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringBootVersion;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import com.pxil.BidAggregatorApplication;

/**
 * <h1>Startup Logger for BidAggregator</h1>
 *
 * <p>
 * This component handles centralized logging during the startup of the
 * BidAggregator application. It captures key runtime information and logs it in
 * a structured, readable format.
 * </p>
 *
 * <h2>Features:</h2>
 * <ul>
 * <li>Structured console logs for startup.</li>
 * <li>Displays active environment profiles, server port, and application
 * name.</li>
 * <li>Measures startup time accurately in milliseconds and seconds.</li>
 * <li>Displays Java and Spring Boot version.</li>
 * <li>Compatible with Spring Boot DevTools and multiple restarts.</li>
 * <li>Fully compatible with Javadoc generation (avoids non-ASCII
 * characters).</li>
 * </ul>
 *
 * <h2>Usage:</h2>
 * <p>
 * Listens for the Spring {@link ApplicationReadyEvent} and logs startup
 * information automatically when the application context is initialized.
 * </p>
 *
 * @author Sanjeev Kumar
 * @version 1.0
 * @since 1.0
 */
@Component
public class StartupLogger {

	private static final Logger log = LoggerFactory.getLogger(StartupLogger.class);

	/** Captures the real startup beginning — safe across restarts and tests */
	private final Instant startTime = Instant.ofEpochMilli(BidAggregatorApplication.BOOT_START);

	private final Environment env;

	/**
	 * Constructs a StartupLogger with the given Spring {@link Environment}.
	 *
	 * @param env the environment to read active profiles and properties from
	 */
	public StartupLogger(Environment env) {
		this.env = env;
	}

	/**
	 * Event listener for {@link ApplicationReadyEvent}.
	 * <p>
	 * Logs startup details including:
	 * <ul>
	 * <li>Application name</li>
	 * <li>Active profile(s)</li>
	 * <li>Server port</li>
	 * <li>Startup time (ms and seconds)</li>
	 * <li>Java version</li>
	 * <li>Spring Boot version</li>
	 * </ul>
	 */
	@EventListener(ApplicationReadyEvent.class)
	public void onReady() {

		Instant endTime = Instant.now();
		long startupMillis = Duration.between(startTime, endTime).toMillis();
		double startupSeconds = startupMillis / 1000.0;

		String activeProfile = String.join(", ", env.getActiveProfiles());
		if (activeProfile.isEmpty())
			activeProfile = "default";

		String port = env.getProperty("server.port", "8080");
		String appName = env.getProperty("spring.application.name", "Bid-Agreegator");
		String javaVersion = System.getProperty("java.version");
		String springBootVersion = SpringBootVersion.getVersion();

		// Structured console log
		log.info("======================================================");
		log.info("[START] {} STARTED SUCCESSFULLY!", appName.toUpperCase());
		log.info("[INIT] Initializing BidAggregator core modules...");
		log.info("======================================================");
		log.info("[CONFIG] Application context initialized successfully!");
		log.info("[INFO] CommandLineRunner executed -- Application is now fully operational!");
		log.info("[SECURE] {} is ready to handle business logic and requests!", appName);
		log.info("======================================================");
		log.info("Author           : Sanjeev Kumar");
		log.info("Environment      : {}", activeProfile);
		log.info("Server Port      : {}", port);
		log.info("Startup Time     : {} ms ({} s)", startupMillis, startupSeconds);
		log.info("JDK Version      : {}", javaVersion);
		log.info("Spring Boot      : {}", springBootVersion);
		log.info("======================================================");
	}
}
