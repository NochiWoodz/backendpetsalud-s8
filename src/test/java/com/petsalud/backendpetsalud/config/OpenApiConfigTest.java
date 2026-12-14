package com.petsalud.backendpetsalud.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.Paths;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Verifica la configuracion global del contrato OpenAPI (sin levantar Spring). */
class OpenApiConfigTest {

    private final OpenApiConfig config = new OpenApiConfig();

    @Test
    @DisplayName("contrato_declaraInformacionDeLaApiYServidorLocal")
    void contrato_declaraInformacionDeLaApiYServidorLocal() {
        OpenAPI api = config.petSaludOpenApi();

        assertEquals("API PetSalud - Clinica Veterinaria", api.getInfo().getTitle());
        assertEquals("1.0.0", api.getInfo().getVersion());
        assertEquals("http://localhost:8080", api.getServers().get(0).getUrl());
    }

    @Test
    @DisplayName("contrato_declaraEsquemaHttpBasicComoRequisitoGlobal")
    void contrato_declaraEsquemaHttpBasicComoRequisitoGlobal() {
        OpenAPI api = config.petSaludOpenApi();

        SecurityScheme esquema = api.getComponents().getSecuritySchemes().get(OpenApiConfig.ESQUEMA_BASIC);
        assertNotNull(esquema);
        assertEquals(SecurityScheme.Type.HTTP, esquema.getType());
        assertEquals("basic", esquema.getScheme());
        assertTrue(api.getSecurity().get(0).containsKey(OpenApiConfig.ESQUEMA_BASIC));
    }

    @Test
    @DisplayName("customizer_agrega401y403SoloCuandoNoEstabanDeclaradas")
    void customizer_agrega401y403SoloCuandoNoEstabanDeclaradas() {
        Operation operacion = new Operation();
        operacion.setResponses(new ApiResponses());
        operacion.getResponses().addApiResponse("403", new ApiResponse().description("Descripcion propia"));
        PathItem ruta = new PathItem().get(operacion);
        OpenAPI api = new OpenAPI().paths(new Paths().addPathItem("/api/citas", ruta));

        config.respuestasDeSeguridad().customise(api);

        assertTrue(operacion.getResponses().containsKey("401"));
        assertEquals("Descripcion propia", operacion.getResponses().get("403").getDescription());
    }
}
