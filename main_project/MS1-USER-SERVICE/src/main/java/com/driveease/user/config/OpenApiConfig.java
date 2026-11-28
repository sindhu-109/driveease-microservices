package com.driveease.user.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Collections;
import java.util.List;

@Configuration
@OpenAPIDefinition(
        security = @SecurityRequirement(name = "bearerAuth")
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT"
)
public class OpenApiConfig {

    @Bean
    public OpenApiCustomizer publicAuthenticationEndpoints() {
        return openApi -> {
            if (openApi.getPaths() == null) return;
            for (String path : List.of("/ms1/signup", "/ms1/signin")) {
                var pathItem = openApi.getPaths().get(path);
                if (pathItem != null && pathItem.getPost() != null) {
                    pathItem.getPost().setSecurity(Collections.emptyList());
                }
            }
        };
    }
}
