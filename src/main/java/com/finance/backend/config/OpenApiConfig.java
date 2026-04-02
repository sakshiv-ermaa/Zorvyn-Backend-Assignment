package com.finance.backend.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title       = "Finance Data Processing & Access Control API",
                version     = "1.0.0",
                description = "Backend for a finance dashboard system. Supports role-based access control "
                            + "(VIEWER / ANALYST / ADMIN), financial record management, and dashboard analytics.",
                contact     = @Contact(name = "Backend Developer", email = "dev@finance.local")
        ),
        servers = @Server(url = "http://localhost:8080", description = "Local Development"),
        security = @SecurityRequirement(name = "BearerAuth")
)
@SecurityScheme(
        name         = "BearerAuth",
        description  = "JWT token. Obtain via POST /api/auth/login, then use as: Bearer <token>",
        scheme       = "bearer",
        type         = SecuritySchemeType.HTTP,
        bearerFormat = "JWT",
        in           = SecuritySchemeIn.HEADER
)
public class OpenApiConfig {
    // All configuration is handled via annotations above
}
