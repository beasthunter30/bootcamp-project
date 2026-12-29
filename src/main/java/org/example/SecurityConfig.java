package org.example;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
class SecurityConfig {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    SecurityFilterChain security(HttpSecurity http) throws Exception {
        return http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/index.html", "/app.js", "/styles.css", "/api/csrf", "/signup", "/error").permitAll()
                .anyRequest().authenticated())
            .formLogin(login -> login.loginPage("/").loginProcessingUrl("/login")
                .defaultSuccessUrl("/dashboard.html", true).failureUrl("/?error").permitAll())
            .logout(logout -> logout.logoutSuccessUrl("/?logout"))
            .headers(headers -> headers.contentSecurityPolicy(csp -> csp.policyDirectives(
                "default-src 'self'; base-uri 'none'; frame-ancestors 'none'; form-action 'self'")))
            .build();
    }
}
