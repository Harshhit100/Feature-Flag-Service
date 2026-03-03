package com.featureflags.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Feature Flag System API",
                version = "1.0.0",
                description = "Enterprise-grade Feature Flag Management System. " +
                        "Supports percentage rollouts, targeting rules, multiple environments, and audit logging.",
                contact = @Contact(name = "Feature Flags Team", email = "support@featureflags.com")
        ),
        servers = {
                @Server(url = "/api", description = "Default server")
        }
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "JWT Authorization header. Example: 'Bearer {token}'"
)
@SecurityScheme(
        name = "apiKey",
        type = SecuritySchemeType.APIKEY,
        paramName = "X-API-Key",
        description = "API Key for SDK access"
)
public class OpenApiConfig {
}
