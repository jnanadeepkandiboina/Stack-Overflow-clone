package com.stackoverflow.clone.config;

import com.stackoverflow.clone.filter.LastSeenFilter;
import com.stackoverflow.clone.ratelimit.QuestionRateLimitFilter;
import org.springframework.beans.factory.annotation.Autowired;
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
public class SecurityConfig {

    @Autowired
    private final LastSeenFilter lastSeenFilter;
    @Autowired
    private final QuestionRateLimitFilter questionRateLimitFilter;

    public SecurityConfig(LastSeenFilter lastSeenFilter, QuestionRateLimitFilter questionRateLimitFilter) {
        this.lastSeenFilter = lastSeenFilter;
        this.questionRateLimitFilter = questionRateLimitFilter;
    }

    @Bean
    public UserDetailsManager userDetailsManager(DataSource dataSource) {

        JdbcUserDetailsManager jdbcUserDetailsManager = new JdbcUserDetailsManager(dataSource);

        jdbcUserDetailsManager.setUsersByUsernameQuery(
                "select email, password, true as enabled from users where email = ?");

        jdbcUserDetailsManager.setAuthoritiesByUsernameQuery(
                "select email, role as authority from users where email = ?");

        return jdbcUserDetailsManager;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)

                .authorizeHttpRequests(auth -> auth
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
                        .anyRequest().authenticated()
                )

                .formLogin(form -> form
                        .loginPage("/auth/login")
                        .loginProcessingUrl("/authenticateTheUser")
                        .defaultSuccessUrl("/", true)
                        .permitAll()
                )

                .logout(logout -> logout.permitAll())

                .addFilterAfter(lastSeenFilter, SecurityContextHolderFilter.class)

                .addFilterAfter(questionRateLimitFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
