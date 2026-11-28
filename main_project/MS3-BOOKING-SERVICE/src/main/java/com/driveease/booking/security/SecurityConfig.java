package com.driveease.booking.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.http.HttpStatus;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(exceptions -> exceptions
                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
            )
            .authorizeHttpRequests(auth -> auth

                // Actuator — open
                .requestMatchers("/actuator/**").permitAll()

                // Swagger UI and OpenAPI documentation — open
                .requestMatchers(
                    "/swagger-ui/**",
                    "/v3/api-docs/**"
                ).permitAll()

                // GET all bookings (admin view) — ADMIN only
                .requestMatchers(HttpMethod.GET, "/ms3/bookings").hasRole("ADMIN")

                .requestMatchers(HttpMethod.GET, "/ms3/bookings/driver/assigned").hasRole("DRIVER")
                .requestMatchers(HttpMethod.GET, "/ms3/bookings/user").hasAnyRole("USER", "ADMIN")
                .requestMatchers(HttpMethod.GET, "/ms3/bookings/*").hasAnyRole("USER", "ADMIN")
                .requestMatchers(HttpMethod.POST, "/ms3/bookings").hasAnyRole("USER", "ADMIN")
                .requestMatchers(HttpMethod.PUT, "/ms3/bookings/*/start", "/ms3/bookings/*/return")
                    .hasAnyRole("USER", "ADMIN", "DRIVER")
                .requestMatchers(HttpMethod.PUT, "/ms3/bookings/*/cancel").hasAnyRole("USER", "ADMIN")

                // All other booking operations — any authenticated user
                // (BookingService enforces ownership — e.g. userId from JWT must match)
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
