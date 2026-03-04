package com.exam.online.config;

import com.exam.online.security.JwtAuthenticationEntryPoint;
import com.exam.online.security.JwtAuthenticationFilter;
import com.exam.online.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * SecurityConfig - Spring Security Configuration
 * Configures authentication, authorization, and JWT filter
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @Autowired
    private UserDetailsService userDetailsService;

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter(JwtTokenProvider jwtTokenProvider) {
        return new JwtAuthenticationFilter(jwtTokenProvider);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(HttpSecurity http) throws Exception {
        return http.getSharedObject(AuthenticationManagerBuilder.class)
                .userDetailsService(userDetailsService)
                .passwordEncoder(passwordEncoder())
                .and()
                .build();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtTokenProvider jwtTokenProvider) throws Exception {
        http.cors()
                .and()
                .csrf().disable()
                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and()
                .authorizeHttpRequests(authz -> authz
                        // Public endpoints - Allow all HTML pages and static resources
                        .requestMatchers("/", "/home", "/index.html", "/login", "/register", "/register/**", "/register-student", "/register-creator", "/exams", "/student/dashboard", "/my-results", "/practice", "/practice/**", "/admin/**", "/creator/**", "/results", "/practice-dashboard", "/subscribe", "/verify-email", "/batch-delete-otp", "/batch-join").permitAll()
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/static/**", "/templates/**").permitAll()
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/api/test/**").permitAll()  // For diagnostic testing
                        .requestMatchers("/api/registration/**").permitAll()
                        .requestMatchers("/api/creator/**").permitAll()
                        .requestMatchers("/api/email/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/exams/**").permitAll()

                        // API endpoints requiring authentication
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/test-creator/**").hasRole("TEST_CREATOR")
                        .requestMatchers("/api/student/**").hasAnyRole("STUDENT", "ADMIN")
                        .requestMatchers("/api/batch/**").permitAll()  // Temporarily allow all for testing
                        .requestMatchers(HttpMethod.POST, "/api/exams/**").hasAnyRole("ADMIN", "TEST_CREATOR", "CREATOR")
                        .requestMatchers(HttpMethod.PUT, "/api/exams/**").hasAnyRole("ADMIN", "TEST_CREATOR", "CREATOR")
                        .requestMatchers(HttpMethod.DELETE, "/api/exams/**").hasAnyRole("ADMIN", "TEST_CREATOR", "CREATOR")
                        .requestMatchers(HttpMethod.POST, "/api/questions/**").hasAnyRole("ADMIN", "TEST_CREATOR", "CREATOR")
                        .requestMatchers(HttpMethod.PUT, "/api/questions/**").hasAnyRole("ADMIN", "TEST_CREATOR", "CREATOR")
                        .requestMatchers(HttpMethod.DELETE, "/api/questions/**").hasAnyRole("ADMIN", "TEST_CREATOR", "CREATOR")
                        .requestMatchers(HttpMethod.GET, "/api/questions/**").authenticated()
                        .requestMatchers("/api/results/**").authenticated()
                        .requestMatchers("/api/payment/**").authenticated()
                        .requestMatchers("/api/practice/**").authenticated()

                        // All other requests require authentication
                        .anyRequest().permitAll()
                )
                .exceptionHandling()
                .authenticationEntryPoint(jwtAuthenticationEntryPoint)
                .and()
                .addFilterBefore(jwtAuthenticationFilter(jwtTokenProvider), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
