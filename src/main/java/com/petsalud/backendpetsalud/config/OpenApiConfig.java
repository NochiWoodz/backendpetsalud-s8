package com.petsalud.backendpetsalud.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Metadatos globales del contrato OpenAPI (OAS 3): informacion de la API, servidor, esquema de
 * seguridad HTTP Basic (el mismo configurado en SecurityConfig) y respuestas 401/403 comunes.
 */
@Configuration
public class OpenApiConfig {

    public static final String ESQUEMA_BASIC = "basicAuth";

    @Bean
    public OpenAPI petSaludOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("API PetSalud - Clinica Veterinaria")
                        .version("1.0.0")
                        .description("Backend de la Clinica Veterinaria PETSALUD: citas, mascotas, expedientes medicos, "
                                + "productos, ventas, recompensas y notificaciones. Las respuestas incluyen enlaces "
                                + "HATEOAS (_links) para navegar entre recursos relacionados. Autenticacion HTTP Basic "
                                + "(email y contrasena) y autorizacion por rol: CLIENTE, VETERINARIO y ADMIN.")
                        .contact(new Contact().name("Equipo PetSalud - Desarrollo Backend II (PBY2202)")))
                .addServersItem(new Server().url("http://localhost:8080").description("Servidor local de desarrollo"))
                .components(new Components().addSecuritySchemes(ESQUEMA_BASIC,
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("basic")
                                .description("HTTP Basic: usuario = email, contrasena = la registrada (se guarda con BCrypt)")))
                .addSecurityItem(new SecurityRequirement().addList(ESQUEMA_BASIC));
    }

    /** Agrega a cada operacion las respuestas 401 y 403 que produce SecurityConfig, si no estaban declaradas. */
    @Bean
    public OpenApiCustomizer respuestasDeSeguridad() {
        return openApi -> openApi.getPaths().values().forEach(pathItem ->
                pathItem.readOperations().forEach(operacion -> {
                    operacion.getResponses().computeIfAbsent("401",
                            codigo -> new ApiResponse().description("No autenticado: faltan credenciales o son invalidas"));
                    operacion.getResponses().computeIfAbsent("403",
                            codigo -> new ApiResponse().description("Autenticado pero sin el rol requerido para este recurso"));
                }));
    }
}
