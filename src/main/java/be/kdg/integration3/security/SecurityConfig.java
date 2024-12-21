package be.kdg.integration3.security;

import be.kdg.integration3.service.UserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.http.HttpMethod;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final UserService userService;

    public SecurityConfig(UserService userService) {
        this.userService = userService; // Injects the UserService which implements UserDetailsService
    }

    /**
     * Define a password encoder (BCrypt is recommended for hashing passwords).
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Configure the authentication provider to use the custom UserDetailsService.
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userService); // Explicitly use the userService as a UserDetailsService
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    /**
     * Configure the security filter chain.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        return httpSecurity
                .csrf(AbstractHttpConfigurer::disable)
                // Configure form login
                .formLogin(httpForm -> {
                    httpForm.loginPage("/login").permitAll();
                    httpForm.defaultSuccessUrl("/home", true);
                })
                // Enable Basic Authentication with default settings
                .httpBasic(Customizer.withDefaults())
                // Configure authorization rules
                .authorizeHttpRequests(registry -> {
                    registry
                            // Public endpoints that don't require authentication
                            .requestMatchers("/how-it-works", "/contact", "/features", "/", "/home", "/register", "/webjars/**", "/login").permitAll()
                            .requestMatchers("/js/**", "/css/**", "/images/**", "/webjars/**").permitAll() // Allow static resources
                            .requestMatchers(HttpMethod.POST, "/profile/*/upload-image").permitAll()
                            .requestMatchers("/images/user/**").permitAll()
                            // Protected endpoints that require specific roles
                            .requestMatchers("/data", "/api/barcodes").hasAuthority("store_owner")
                            .requestMatchers("/customer/barcode").hasAuthority("customer")
                            // All other endpoints require authentication
                            .anyRequest().authenticated();
                })
                .build();
    }
}
