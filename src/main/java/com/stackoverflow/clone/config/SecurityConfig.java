package com.stackoverflow.clone.config;

import com.stackoverflow.clone.filter.LastSeenFilter;
import com.stackoverflow.clone.ratelimit.QuestionRateLimitFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.context.SecurityContextHolderFilter;

import javax.sql.DataSource;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final LastSeenFilter lastSeenFilter;
    private final QuestionRateLimitFilter questionRateLimitFilter;

    /**
     * Configures the UserDetailsManager to use JDBC authentication.
     * It defines the queries to retrieve user details and authorities from the database.
     *
     * @param dataSource The data source to connect to the database.
     * @return A configured JdbcUserDetailsManager.
     */
    @Bean
    public UserDetailsManager userDetailsManager(DataSource dataSource) {
        JdbcUserDetailsManager jdbcUserDetailsManager = new JdbcUserDetailsManager(dataSource);

        // Query to fetch user details (username, password, enabled status)
        jdbcUserDetailsManager.setUsersByUsernameQuery(
                "select email, password, true as enabled from users where email = ?");

        // Query to fetch user authorities (roles)
        jdbcUserDetailsManager.setAuthoritiesByUsernameQuery(
                "select email, role as authority from users where email = ?");

        return jdbcUserDetailsManager;
    }

    /**
     * Configures the security filter chain.
     * This method defines which requests are public, configures form login, logout,
     * and adds custom filters for last seen tracking and rate limiting.
     *
     * @param http The HttpSecurity object to configure security settings.
     * @return The built SecurityFilterChain.
     * @throws Exception If an error occurs during configuration.
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                // Disable CSRF for simplicity (consider enabling for production with proper configuration)
                .csrf(AbstractHttpConfigurer::disable)

                // Configure authorization rules
                .authorizeHttpRequests(auth -> auth
                        // Publicly accessible endpoints
                        .requestMatchers(
                                "/auth/login",
                                "/auth/signup",
                                "/auth/createuser",
                                "/fragments/**",
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/api/vote/**",
                                "/post/view/**",
                                "/",
                                "/profile/view",
                                "/questions/search/**",
                                "/auth/verify-otp",
                                "/tags"
                        ).permitAll()
                        // All other requests require authentication
                        .anyRequest().authenticated()
                )

                // Configure form-based login
                .formLogin(form -> form
                        .loginPage("/auth/login") // Custom login page
                        .loginProcessingUrl("/authenticateTheUser") // URL to submit the login form
                        .defaultSuccessUrl("/", true) // Redirect to home on success
                        .permitAll()
                )

                // Configure logout
                .logout(logout -> logout.permitAll())

                // Add custom filter to update user's "last seen" timestamp
                .addFilterAfter(lastSeenFilter, SecurityContextHolderFilter.class)

                // Add custom filter for rate limiting questions
                .addFilterAfter(questionRateLimitFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
