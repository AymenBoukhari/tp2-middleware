package com.app.listings.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.app.listings.application.service.UserService;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(UserService userService) {
        return email -> {
            var user = userService.findByEmail(email);

            if (user == null) {
                throw new UsernameNotFoundException(email);
            }

            return User.withUsername(user.getEmail())
                    .password(user.getPasswordHash())
                    .roles(user.getRole() == null
                            ? "SELLER"
                            : user.getRole().name())
                    .build();
        };
    }

    @Bean
    public DaoAuthenticationProvider daoAuthenticationProvider(
            UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            DaoAuthenticationProvider daoAuthenticationProvider
    ) throws Exception {

        http
            .authenticationProvider(daoAuthenticationProvider)

            .csrf(csrf -> csrf.disable())

            .httpBasic(basic -> {
            })

            .sessionManagement(session -> session
                    .sessionCreationPolicy(
                            SessionCreationPolicy.STATELESS
                    ))

            .authorizeHttpRequests(auth -> auth

                    // Public endpoints
                    .requestMatchers(
                            "/auth/register",
                            "/actuator/**",
                            "/v3/api-docs/**",
                            "/swagger-ui/**",
                            "/swagger-ui.html"
                    ).permitAll()

                    // TP2 messaging endpoints.
                    // This must appear before /listings/**.
                    .requestMatchers("/listings/*/messages")
                    .authenticated()

                    // Public listing search/read endpoints
                    .requestMatchers(
                            HttpMethod.GET,
                            "/listings",
                            "/listings/**"
                    ).permitAll()

                    // Listing management is restricted to sellers
                    .requestMatchers(
                            HttpMethod.POST,
                            "/listings",
                            "/listings/**"
                    ).hasRole("SELLER")

                    .requestMatchers(
                            HttpMethod.PUT,
                            "/listings",
                            "/listings/**"
                    ).hasRole("SELLER")

                    .requestMatchers(
                            HttpMethod.DELETE,
                            "/listings",
                            "/listings/**"
                    ).hasRole("SELLER")

                    // Everything else requires authentication
                    .anyRequest().authenticated()
            );

        return http.build();
    }
}
