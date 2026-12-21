package com.hcl.books;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import org.springframework.context.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@EnableMethodSecurity
public class AccessPolicy {
    @Bean
    PasswordEncoder encoder() { return new BCryptPasswordEncoder(); }

    @Bean
    ApplicationRunner admin(RegistrationService registration, @Value("${BOOKS_ADMIN_PASSWORD}") String password) {
        return args -> registration.seedAdmin(password);
    }

    public static void reject(HttpServletRequest request, HttpServletResponse response, int status) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        String message = status == 401 ? "Authentication required" : "Access denied";
        String error = status == 401 ? "Unauthorized" : "Forbidden";
        response.getWriter().write("{\"timestamp\":\"" + java.time.Instant.now()
                + "\",\"status\":" + status + ",\"error\":\"" + error
                + "\",\"message\":\"" + message + "\",\"path\":\""
                + request.getRequestURI() + "\"}");
    }

    public static HttpSecurity rules(HttpSecurity http) throws Exception {
        return http.csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(a -> a
                    .requestMatchers("/error","/swagger-ui/**","/swagger-ui.html","/v3/api-docs/**").permitAll()
                    .requestMatchers(HttpMethod.POST,"/auth/register","/auth/login","/auth/refresh","/auth/logout").permitAll()
                    .requestMatchers(HttpMethod.GET,"/books/**").authenticated()
                    .requestMatchers("/books/**").hasRole("ADMIN")
                    .anyRequest().authenticated())
                .exceptionHandling(e -> e
                    .authenticationEntryPoint((q,r,x) -> reject(q,r,401))
                    .accessDeniedHandler((q,r,x) -> reject(q,r,403)));
    }
}
