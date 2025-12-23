package com.pxil.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

import com.pxil.config.filters.JwtAuthFilter;
import com.pxil.config.filters.PublicDynamicLogPathFilter;
import com.pxil.config.filters.SystemCUserFilter;
import com.pxil.config.filters.SystemCUserPreAuthFilter;

/**
 * ---------------------------------------------------------------------------
 * Spring Security Configuration
 * ---------------------------------------------------------------------------
 *
 * Author : Sanjeev Kumar
 * Date   : 2025-12-22
 *
 * Multi-chain security configuration:
 *
 * 1. JWT Security Chain         → /api/secure/**  (application users)
 * 2. System Security Chain      → /api/system/**  (system/service users)
 * 3. Public Security Chain      → /auth/**, /health/**, /swagger/**, /v3/api-docs/**
 *
 * Key principles:
 * • Filters isolated per chain using securityMatcher
 * • MDC is populated per chain using pre-auth filters
 * • Stateless APIs (no sessions)
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    // =====================================================================
    // Dependencies
    // =====================================================================
    private final JwtAuthFilter jwtAuthFilter;
    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter,
                          CustomUserDetailsService userDetailsService) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.userDetailsService = userDetailsService;
    }

    // =====================================================================
    // 1. JWT SECURITY CHAIN (Application Users)
    // =====================================================================
    @Bean
    @Order(1)
    public SecurityFilterChain jwtSecurityChain(HttpSecurity http,
                                                JwtAuthFilter jwtAuthFilter) throws Exception {

        http.securityMatcher("/api/secure/**")
            .csrf(csrf -> csrf.disable())
            .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/secure/admin/**")
                .hasAnyAuthority("ROLE_ADMIN", "ROLE_SUPER_ADMIN")
                .anyRequest().authenticated())
            .authenticationProvider(authenticationProvider());

        // JWT filter executes only for this chain
        http.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // =====================================================================
    // 2. SYSTEM SECURITY CHAIN (System/Service Users)
    // =====================================================================
    @Bean
    @Order(2)
    public SecurityFilterChain systemSecurityChain(HttpSecurity http,
                                                   SystemCUserPreAuthFilter systemCUserPreAuthFilter,
                                                   SystemCUserFilter systemCUserFilter) throws Exception {

        http.securityMatcher("/api/system/**")
            .csrf(csrf -> csrf.disable())
            .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth.anyRequest().hasAuthority("ROLE_SYSTEM"))
            .httpBasic(basic -> {});

        // Populate MDC before Basic Auth
        http.addFilterBefore(systemCUserPreAuthFilter, BasicAuthenticationFilter.class);

        // Validate X-CUser after Basic Auth
        http.addFilterAfter(systemCUserFilter, BasicAuthenticationFilter.class);

        return http.build();
    }

    // Instantiate system pre-auth filter for MDC
    @Bean
    public SystemCUserPreAuthFilter systemCUserPreAuthFilter() {
        return new SystemCUserPreAuthFilter();
    }

    // Instantiate system header validation filter
    @Bean
    public SystemCUserFilter systemCUserFilter() {
        return new SystemCUserFilter();
    }

    // =====================================================================
    // 3. PUBLIC SECURITY CHAIN (No Authentication)
    // =====================================================================
    @Bean
    @Order(3)
    public SecurityFilterChain publicSecurityChain(HttpSecurity http,
                                                   PublicDynamicLogPathFilter publicDynamicLogPathFilter) throws Exception {

        http.securityMatcher("/auth/**", "/health/**", "/swagger/**", "/v3/api-docs/**")
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());

        // Populate MDC for public endpoints only
        http.addFilterBefore(publicDynamicLogPathFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // Instantiate public filter
    @Bean
    public PublicDynamicLogPathFilter publicDynamicLogPathFilter() {
        return new PublicDynamicLogPathFilter();
    }

    // =====================================================================
    // AUTHENTICATION INFRASTRUCTURE (Common)
    // =====================================================================
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
