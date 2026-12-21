package com.hcl.day38;

import com.hcl.books.*;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {
    @Bean
    io.swagger.v3.oas.models.OpenAPI api() {
        var scheme = new io.swagger.v3.oas.models.security.SecurityScheme()
                .type(io.swagger.v3.oas.models.security.SecurityScheme.Type.HTTP)
                .scheme("bearer");
        return new io.swagger.v3.oas.models.OpenAPI()
                .components(new io.swagger.v3.oas.models.Components().addSecuritySchemes("account", scheme))
                .addSecurityItem(new io.swagger.v3.oas.models.security.SecurityRequirement().addList("account"));
    }

    @Bean
    SecurityFilterChain security(HttpSecurity http, JwtService jwt, LibraryUsers users) throws Exception {
        return AccessPolicy.rules(http)
                .addFilterBefore(new JwtFilter(jwt, users), UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}
