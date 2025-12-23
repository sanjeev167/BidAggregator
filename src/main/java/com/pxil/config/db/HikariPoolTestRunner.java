package com.pxil.config.db;

import java.sql.Connection;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import com.zaxxer.hikari.HikariDataSource;

/**
 * HikariPoolTestRunner for BidAggregator
 *
 * <p>
 * A Spring Boot {@link CommandLineRunner} used for runtime verification of the
 * configured HikariCP DataSource during the startup of the BidAggregator
 * application.
 * </p>
 *
 * <h2>Purpose</h2>
 * <p>
 * Ensures that the database connection pool (HikariCP) is properly initialized,
 * configured, and operational when BidAggregator starts up. The runner helps
 * detect early misconfigurations in JDBC URL, credentials, or pool sizing.
 * </p>
 *
 * <h2>Configuration</h2>
 * <p>
 * The runner executes only when explicitly enabled in the
 * {@code application.properties} or {@code application.yml} file under the
 * following key:
 * </p>
 *
 * <pre>{@code
 * BidAggregator.db.test-runner-enabled=true
 * }</pre>
 *
 * <h2>Responsibilities</h2>
 * <ul>
 * <li>Validate that a {@link DataSource} bean is correctly injected.</li>
 * <li>Display core HikariCP pool configuration such as pool name and size.</li>
 * <li>Attempt to fetch a live database connection to verify connectivity.</li>
 * <li>Gracefully handle and log initialization errors.</li>
 * </ul>
 *
 * <h2>Logging Behavior</h2>
 * <ul>
 * <li>Uses {@link Logger} for structured startup logs.</li>
 * <li>No use of {@code System.out.println} or {@code printStackTrace()}.</li>
 * <li>Provides clear success and failure indicators with contextual
 * information.</li>
 * </ul>
 *
 * <h3>Example Log Output</h3>
 * 
 * <pre>
 *  INFO com.pxil.config.db.HikariPoolTestRunner - Starting HikariCP pool verification...
 *  INFO com.pxil.config.db.HikariPoolTestRunner - DataSource implementation: com.zaxxer.hikari.HikariDataSource
 *  INFO com.pxil.config.db.HikariPoolTestRunner - Hikari Pool Name: BidAggregator-Pool
 *  INFO com.pxil.config.db.HikariPoolTestRunner - Active Connections (initial): 0
 *  INFO com.pxil.config.db.HikariPoolTestRunner - Successfully obtained a connection to PostgreSQL
 * </pre>
 *
 * <h3>Author</h3>
 * <ul>
 * <li><b>Name:</b> Sanjeev Kumar</li>
 * <li><b>Version:</b> 1.0</li>
 * <li>13-Dec-2025</li>
 * </ul>
 */

@Component
public class HikariPoolTestRunner implements CommandLineRunner {

	private static final Logger log = LoggerFactory.getLogger(HikariPoolTestRunner.class);

	private final DataSource dataSource;

	@Autowired
	private Environment env;

	/**
	 * Constructs a HikariPoolTestRunner with the given {@link DataSource}.
	 *
	 * @param dataSource the injected DataSource to validate
	 */
	public HikariPoolTestRunner(DataSource dataSource) {
		this.dataSource = dataSource;
	}

	@Override
	public void run(String... args) {

		// ---------------------------------------------------------------
		// Step 1: Check if runner is enabled via environment property
		// ---------------------------------------------------------------
		boolean isEnabled = Boolean.parseBoolean(env.getProperty("BidAggregator.db.test-runner-enabled", "false"));

		if (!isEnabled) {
			log.info("⚙️  HikariPoolTestRunner is disabled via configuration.");
			return;
		}

		log.info("🚀 Starting HikariCP DataSource verification for BidAggregator...");

		// ---------------------------------------------------------------
		// Step 2: Verify DataSource presence and type
		// ---------------------------------------------------------------
		if (dataSource == null) {
			log.error("❌ DataSource was not injected (null). Check your Spring configuration.");
			return;
		}

		log.info("✅ DataSource implementation: {}", dataSource.getClass().getName());

		if (dataSource instanceof HikariDataSource) {
			HikariDataSource hikariDataSource = (HikariDataSource) dataSource;

			log.info("✅ Hikari Pool Name: {}", hikariDataSource.getPoolName());
			log.info("✅ Maximum Pool Size: {}", hikariDataSource.getMaximumPoolSize());
			log.info("✅ Minimum Idle: {}", hikariDataSource.getMinimumIdle());

			if (hikariDataSource.getHikariPoolMXBean() != null) {
				log.info("✅ Active Connections (initial): {}",
						hikariDataSource.getHikariPoolMXBean().getActiveConnections());
			}
		} else {
			log.warn("⚠️ DataSource is not an instance of HikariDataSource — type: {}",
					dataSource.getClass().getSimpleName());
		}

		// ---------------------------------------------------------------
		// Step 3: Test database connection acquisition
		// ---------------------------------------------------------------
		try (Connection conn = dataSource.getConnection()) {
			log.info("✅ Successfully obtained a connection from HikariCP pool.");
			log.info("Database Product: {} {}", conn.getMetaData().getDatabaseProductName(),
					conn.getMetaData().getDatabaseProductVersion());
		} catch (Exception e) {
			log.error("❌ Failed to obtain connection from HikariCP pool.", e);
		}

		log.info("🏁 HikariCP pool verification for BidAggregator completed.");
	}
}
