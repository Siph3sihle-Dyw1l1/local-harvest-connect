package com.localharvestconnect.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security configuration for Local Harvest Connect. Defines access rules
 * and stops the redirect loop for JSP resources.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                // 1. PUBLIC ACCESS: Stop redirect loops by permitting these paths explicitly
                .requestMatchers("/login", "/register", "/h2-console/**").permitAll()
                // Permit internal JSP view folder and static assets (CSS, images)
                .requestMatchers("/WEB-INF/views/**", "/static/**", "/css/**", "/js/**").permitAll()
                // 2. ROLE-BASED AUTHORIZATION
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/farmer/**").hasRole("FARMER")
                .requestMatchers("/marketplace/**", "/orders/**").hasAnyRole("BUYER", "FARMER")
                // 3. SECURE EVERYTHING ELSE
                .requestMatchers("/dashboard").authenticated()
                .anyRequest().authenticated()
                )
                .formLogin(form -> form
                .loginPage("/login") // GET /login from your AuthController
                .loginProcessingUrl("/login") // POST /login processed by Spring Security
                .defaultSuccessUrl("/dashboard", true) // Redirect to dashboard logic after success
                .failureUrl("/login?error=true")
                .permitAll()
                )
                .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
                )
                // 4. DEV SETTINGS: Allow H2 Console and frame options
                .csrf(csrf -> csrf
                .ignoringRequestMatchers("/h2-console/**")
                )
                .headers(headers -> headers
                .frameOptions(frame -> frame.sameOrigin())
                );

        return http.build();
    }

    /**
     * BCrypt password encoder for securing user credentials.Ensure your
 UserService uses this when registering new users.
     * @return 
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
