package com.example.demo.infrastructure.config.auth;

import com.example.demo.application.filter.VerifyFixedTokenFilter;
import com.example.demo.application.filter.VerifyJwtTokenFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class WebSecurityConfig {

  @Value("${spring.main.web-application-type}")
  private String applicationType;

  private static final String[] AUTH_WHITELIST = {
    "/",
    "/api/login",
    // -- API document
    "/swagger-ui/**",
    "/v3/api-docs/**",
    // -- Prometheus
    "/actuator/**"
  };

  private static final String WEB_APPLICATION_TYPE = "servlet";

  private final AuthEntryPointJwt authEntryPointJwt;

  public WebSecurityConfig(AuthEntryPointJwt authEntryPointJwt) {
    this.authEntryPointJwt = authEntryPointJwt;
  }

  @Bean
  public VerifyJwtTokenFilter jwtAuthenticationFilter() {
    return new VerifyJwtTokenFilter();
  }

  @Bean
  public VerifyFixedTokenFilter fixedTokenAuthenticationFilter() {
    return new VerifyFixedTokenFilter();
  }

  @Bean
  public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
    return authConfig.getAuthenticationManager();
  }

  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    if (applicationType.equals(WEB_APPLICATION_TYPE)) {
      http
          .cors(cors -> cors.configurationSource(corsConfigurationSource()))
          .csrf(AbstractHttpConfigurer::disable)
          .authorizeHttpRequests(auth -> auth
              .requestMatchers(AUTH_WHITELIST).permitAll()
              .requestMatchers("/api/admin/**").hasRole("ADMIN")
              .requestMatchers("/api/db/**").hasAnyRole("ADMIN", "DBA")
              .anyRequest().authenticated()
          )
          .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
          .exceptionHandling(ex -> ex.authenticationEntryPoint(authEntryPointJwt))
          .addFilterBefore(fixedTokenAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class)
          .addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);
    }
    return http.build();
  }

  @Bean
  CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();
    // update your allowed domains here
    configuration.setAllowedOrigins(List.of("https://phamduyhieu.com"));
    configuration.setAllowedHeaders(
            Arrays.asList(
                    "Authorization",
                    "Content-Type",
                    "Cache-Control",
                    "Verify-Token",
                    "apikey"));
    configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
  }
}
