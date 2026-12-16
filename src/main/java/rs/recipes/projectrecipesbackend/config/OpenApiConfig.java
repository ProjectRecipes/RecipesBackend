package rs.recipes.projectrecipesbackend.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger UI settings: adds the "Authorize" button where a JWT from /api/auth/login is entered.
 * Swagger then sends it as "Authorization: Bearer ..." with every request,
 * so endpoints that require login can be tested directly.
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(title = "Recipes API", version = "v1"),
        security = @SecurityRequirement(name = "bearerAuth"))
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT")
public class OpenApiConfig {
}