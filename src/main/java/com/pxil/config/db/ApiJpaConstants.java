package com.pxil.config.db;

/**
 * CLASS: ApiJpaConstants
 *
 * PURPOSE
 * Centralized configuration constants for the BidAggregator API Service Persistence Layer.
 * This class serves as a single source of truth for:
 *   - JPA entity package locations
 *   - Spring Data JPA repository package locations
 *   - Persistence unit name
 *
 * ROLE IN APPLICATION
 * Used by {@link ApiServicePersistenceConfig} to:
 *   1. Register JPA entity packages for scanning
 *   2. Bind repository packages to the correct EntityManager
 *   3. Define the persistence unit name used in JPA setup
 *
 * DESIGN PRINCIPLES
 * - Single Responsibility: Holds only configuration metadata
 * - Centralized Control: Adding new entities or repositories requires updating one place
 * - Consistency: Ensures all JPA configuration beans use consistent references
 *
 * PACKAGE STRUCTURE OVERVIEW
 * Each module maintains its own entities and repositories:
 *
 * | Module           | Entity Package           | Repository Package     |
 * |------------------|--------------------------|-------------------------|
 * | Security / Core  | com.pxil.entities.sec    | com.pxil.repo.sec       |
 *
 * DEVELOPER NOTES
 * - When adding new modules (e.g., notifications):
 *   1. Add the entity package to {@link #API_SERVICE_PKG_ENTITIES_ARRAY}
 *   2. Add a repository package constant
 *   3. Include it in @EnableJpaRepositories in {@link ApiServicePersistenceConfig}
 *
 * Author  : Sanjeev Kumar
 * Created : 08-Jan-2025
 * Version : 1.2
 */

public class ApiJpaConstants {

    // ---------------------------------------------------------------------------------------------------------
    // 🔹 Persistence Unit Identifier
    // ---------------------------------------------------------------------------------------------------------
    /**
     * Name of the JPA persistence unit for BidAggregator API Service.
     * Must match {@link ApiServicePersistenceConfig#entityManagerFactory} configuration.
     */
    public static final String API_SERVICE_JPA_UNIT = "ApiService";

    // ---------------------------------------------------------------------------------------------------------
    // 🔹 Entity Package Definitions
    // ---------------------------------------------------------------------------------------------------------
    /**
     * Package(s) containing JPA entity classes to be scanned by the EntityManagerFactory.
     */
    public static final String[] API_SERVICE_PKG_ENTITIES_ARRAY = new String[] {
        "com.pxil.entities.sec"
    };

    // ---------------------------------------------------------------------------------------------------------
    // 🔹 Repository Package Definitions
    // ---------------------------------------------------------------------------------------------------------
    /**
     * Package containing Spring Data JPA repository interfaces.
     * Registered via {@link org.springframework.data.jpa.repository.config.EnableJpaRepositories}.
     */
    public static final String PKG_REPO = "com.pxil.repo.sec";

    // ---------------------------------------------------------------------------------------------------------
    // END OF CONSTANTS CLASS
    // ---------------------------------------------------------------------------------------------------------
}
