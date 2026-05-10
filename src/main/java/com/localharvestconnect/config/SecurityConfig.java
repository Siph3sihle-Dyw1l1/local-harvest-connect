package com.localharvestconnect.config;

import com.localharvestconnect.services.UserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * SecurityConfig — Spring Security configuration.
 * <p>
 * Assessment 4 & 5 requirements:
 * - Access restricted by logged-on user (10 marks)
 * - Anonymous users redirected to login (not shown 403)
 * - Role-based menu and page content
 * - Restriction of users on pages for which they are not authenticated
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // ── Public access ──────────────────────────────────────────
                        .requestMatchers(
                                "/login", "/register", "/setup",
                                "/css/**", "/js/**", "/img/**",
                                "/h2-console/**", "/error"
                        ).permitAll()

                        // ── Admin only ─────────────────────────────────────────────
                        .requestMatchers("/admin/**").hasRole("ADMIN")

                        // ── Farmer only ────────────────────────────────────────────
                        .requestMatchers(
                                "/farmer/**"
                        ).hasRole("FARMER")

                        // ── Buyer only ─────────────────────────────────────────────
                        .requestMatchers(
                                "/marketplace/**",
                                "/marketplace",
                                "/orders/**"
                        ).hasAnyRole("BUYER", "ADMIN")

                        // ── Dashboard redirect — any authenticated user ─────────────
                        .requestMatchers("/dashboard").authenticated()

                        // ── Everything else requires authentication ────────────────
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/dashboard", true)
                        .failureUrl("/login?error=true")
                        .usernameParameter("username")
                        .passwordParameter("password")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout=true")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID", "remember-me")
                        .permitAll()
                )
                .rememberMe(rm -> rm
                        .key("localharvestconnect-remember-me-key-2026")
                        .tokenValiditySeconds(7 * 24 * 60 * 60)  // 7 days
                        .rememberMeParameter("remember-me")
                )
                .exceptionHandling(ex -> ex
                        // Unauthenticated users → redirect to login (not 403)
                        .authenticationEntryPoint((req, res, authEx) ->
                                res.sendRedirect("/login"))
                        // Authenticated users accessing wrong role → access denied page
                        .accessDeniedPage("/error")
                )
                // Allow H2 console frames (dev only)
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers("/h2-console/**")
                )
                .headers(headers -> headers
                        .frameOptions(frame -> frame.sameOrigin())
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
