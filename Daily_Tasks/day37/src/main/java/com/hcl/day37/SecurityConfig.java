package com.hcl.day37;

import com.hcl.books.AccessPolicy;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean
    io.swagger.v3.oas.models.OpenAPI api() {
        var scheme = new io.swagger.v3.oas.models.security.SecurityScheme()
                .type(io.swagger.v3.oas.models.security.SecurityScheme.Type.HTTP)
                .scheme("basic");
        return new io.swagger.v3.oas.models.OpenAPI()
                .components(new io.swagger.v3.oas.models.Components().addSecuritySchemes("account", scheme))
                .addSecurityItem(new io.swagger.v3.oas.models.security.SecurityRequirement().addList("account"));
    }

    @Bean
    SecurityFilterChain security(HttpSecurity http) throws Exception {
        return AccessPolicy.rules(http)
                .httpBasic(basic -> basic.authenticationEntryPoint((q,r,x) -> AccessPolicy.reject(q,r,401)))
                .build();
    }
}
