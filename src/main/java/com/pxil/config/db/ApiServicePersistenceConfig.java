package com.pxil.config.db;

import java.util.HashMap;
import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

/**
 * CONFIGURATION CLASS: ApiServicePersistenceConfig
 *
 * PURPOSE
 * Defines the JPA persistence configuration for the BidAggregator API Service:
 *   - HikariCP DataSource
 *   - EntityManagerFactory
 *   - JpaTransactionManager
 *
 * Ensures a clean separation of persistence logic for API service modules, providing:
 *   - Connection pooling
 *   - Entity scanning
 *   - Transaction management
 *
 * HIGHLIGHTS
 * 1. HikariCP DataSource with configurable pool size, timeout, and validation settings.
 * 2. EntityManagerFactory scanning only the packages defined in ApiJpaConstants.
 * 3. JpaTransactionManager bound to this persistence context.
 * 4. Uses Spring Environment to dynamically read datasource and Hibernate properties.
 *
 * Author  : Sanjeev Kumar
 * Created : 13-Dec-2025
 * Version : 1.2
 */

@Configuration
@EnableTransactionManagement
@PropertySource("classpath:application.properties")
@EnableJpaRepositories(
        basePackages = { ApiJpaConstants.PKG_REPO },
        entityManagerFactoryRef = "apiServiceEntityManagerFactory",
        transactionManagerRef = "apiServiceTransactionManager"
)
public class ApiServicePersistenceConfig {

    @Autowired
    private Environment env;

    // ---------------------------------------------------------------------------------------------------------
    // 🔹 DataSource Configuration (HikariCP)
    // ---------------------------------------------------------------------------------------------------------
    /**
     * Configures a HikariCP DataSource using application properties.
     * Provides connection pooling, timeout management, and validation.
     *
     * @return DataSource instance
     */
    @Bean(name = "apiServiceDataSource")
    public DataSource apiServiceDataSource() {
        HikariConfig config = new HikariConfig();

        config.setDriverClassName(env.getRequiredProperty("spring.datasource.driver-class-name"));
        config.setJdbcUrl(env.getRequiredProperty("spring.datasource.url"));
        config.setUsername(env.getRequiredProperty("spring.datasource.username"));
        config.setPassword(env.getRequiredProperty("spring.datasource.password"));

        // HikariCP optional settings
        config.setMaximumPoolSize(Integer.parseInt(env.getProperty("spring.datasource.hikari.maximum-pool-size", "10")));
        config.setMinimumIdle(Integer.parseInt(env.getProperty("spring.datasource.hikari.minimum-idle", "2")));
        config.setIdleTimeout(Long.parseLong(env.getProperty("spring.datasource.hikari.idle-timeout", "300000")));
        config.setMaxLifetime(Long.parseLong(env.getProperty("spring.datasource.hikari.max-lifetime", "1800000")));
        config.setConnectionTimeout(Long.parseLong(env.getProperty("spring.datasource.hikari.connection-timeout", "30000")));
        config.setPoolName(env.getProperty("spring.datasource.hikari.pool-name", "BidAggregator_HikariCP"));
        config.setInitializationFailTimeout(10000);
        config.setValidationTimeout(Long.parseLong(env.getProperty("spring.datasource.hikari.validation-timeout", "5000")));
        config.setConnectionTestQuery("SELECT 1");

        return new HikariDataSource(config);
    }

    // ---------------------------------------------------------------------------------------------------------
    // 🔹 EntityManagerFactory Configuration
    // ---------------------------------------------------------------------------------------------------------
    /**
     * Configures the LocalContainerEntityManagerFactoryBean for JPA.
     * Scans entity packages defined in `ApiJpaConstants` and sets Hibernate properties.
     *
     * @return LocalContainerEntityManagerFactoryBean instance
     */
    @Bean(name = "apiServiceEntityManagerFactory")
    public LocalContainerEntityManagerFactoryBean apiServiceEntityManagerFactory() {
        LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
        em.setDataSource(apiServiceDataSource());
        em.setPackagesToScan(ApiJpaConstants.API_SERVICE_PKG_ENTITIES_ARRAY);
        em.setPersistenceUnitName(ApiJpaConstants.API_SERVICE_JPA_UNIT);

        HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
        vendorAdapter.setShowSql(Boolean.parseBoolean(env.getProperty("spring.jpa.show-sql", "false")));
        em.setJpaVendorAdapter(vendorAdapter);

        HashMap<String, Object> jpaProperties = new HashMap<>();
        jpaProperties.put("hibernate.dialect", env.getProperty("spring.jpa.properties.hibernate.dialect"));
        jpaProperties.put("hibernate.format_sql", env.getProperty("spring.jpa.properties.hibernate.format_sql", "true"));
        jpaProperties.put("hibernate.hbm2ddl.auto", env.getProperty("spring.jpa.hibernate.ddl-auto", "none"));
        jpaProperties.put("hibernate.boot.allow_jdbc_metadata_access", false);

        em.setJpaPropertyMap(jpaProperties);

        return em;
    }

    // ---------------------------------------------------------------------------------------------------------
    // 🔹 Transaction Manager Configuration
    // ---------------------------------------------------------------------------------------------------------
    /**
     * Configures a JpaTransactionManager tied to the API Service EntityManagerFactory.
     *
     * @return PlatformTransactionManager instance
     */
    @Bean(name = "apiServiceTransactionManager")
    public PlatformTransactionManager apiServiceTransactionManager() {
        JpaTransactionManager transactionManager = new JpaTransactionManager();
        transactionManager.setEntityManagerFactory(apiServiceEntityManagerFactory().getObject());
        return transactionManager;
    }

    // ---------------------------------------------------------------------------------------------------------
    // END OF CONFIGURATION
    // ---------------------------------------------------------------------------------------------------------
}
