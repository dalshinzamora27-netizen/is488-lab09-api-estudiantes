package pe.edu.unsch.apiestudiantes.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * Documentacion OpenAPI / Swagger UI.
 * Declara el esquema "bearerAuth" para que Swagger UI muestre el boton "Authorize"
 * y envie el token JWT en cada solicitud.
 */
@Configuration
@OpenAPIDefinition(info = @Info(
        title = "API REST - Gestión de Estudiantes",
        version = "1.0",
        description = "IS488 Arquitectura de Software - Laboratorio 09. "
                + "CRUD de estudiantes protegido con JWT. "
                + "1) Ejecute POST /api/v1/auth/login  2) Copie el token  3) Pulse Authorize."))
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT")
public class OpenApiConfig {
}
