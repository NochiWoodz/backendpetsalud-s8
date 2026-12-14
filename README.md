# PetSalud Backend - Semana 8 (Desarrollo Backend II, PBY2202) - Evaluacion sumativa

Backend Spring Boot 3.3.6 (Java 17+) de la Clinica Veterinaria PETSALUD. Esta version agrega, sobre la autenticacion HTTP Basic + BCrypt
y la autorizacion por rol de la Semana 6:

- **Documentacion OpenAPI 3** (springdoc-openapi 2.6.0) con **Swagger UI** interactivo.
- **HATEOAS** (`EntityModel` / `CollectionModel`): cada respuesta incluye `_links` para navegar entre recursos (cita -> mascota -> expediente ...).
- Manejo uniforme de errores (`ProblemDetail`, RFC 7807): 400 para datos invalidos y 409 para conflictos de estado.

## Ejecutar sin MySQL (perfil `dev`, H2 en memoria con datos de demostracion)

```
mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"      (Windows)
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev          (Linux/macOS)
```

| Recurso | URL |
|---|---|
| Swagger UI | http://localhost:8080/swagger-ui.html |
| Contrato OpenAPI (JSON) | http://localhost:8080/v3/api-docs |
| Contrato OpenAPI (YAML) | http://localhost:8080/v3/api-docs.yaml |

Usuarios de prueba (solo perfil `dev`): `admin@petsalud.cl` / `Admin123!`, `vet@petsalud.cl` / `Vet123!`, `cliente@petsalud.cl` / `Cliente123!`.
En Swagger UI use el boton **Authorize** (HTTP Basic). Con el perfil por defecto la aplicacion usa MySQL (ver `application.properties`).

## Endpoints principales y enlaces HATEOAS

| Recurso | Endpoints | Enlaces (`_links`) |
|---|---|---|
| Citas | `GET/POST /api/citas`, `GET /api/citas/{id}`, `PUT /api/citas/{id}/estado`, `DELETE /api/citas/{id}`, por mascota / veterinario / fechas | self, citas, mascota, citas-de-la-mascota, expediente, veterinario, agenda-del-veterinario y, solo si esta Agendada, **completar** y **cancelar** |
| Mascotas | `POST /api/mascotas/propietario/{id}`, `GET/PUT/DELETE /api/mascotas/{id}`, `GET /api/mascotas/propietario/{id}` | self, citas, expediente, propietario, mascotas-del-propietario |
| Expedientes | `GET/POST /api/expedientes`, `GET/DELETE /api/expedientes/{id}`, `GET /api/expedientes/mascota/{id}` | self, expedientes, mascota, expediente-de-la-mascota, veterinario |
| Productos | `GET/POST /api/productos`, `GET/PUT/DELETE /api/productos/{id}`, por categoria / stock bajo | self, productos, misma-categoria |
| Ventas | `GET/POST /api/ventas`, `GET /api/ventas/{id}`, `GET /api/ventas/usuario/{id}` | self, ventas, usuario, ventas-del-usuario, producto (uno por producto vendido) |
| Recompensas | `POST/GET /api/recompensas/usuario/{id}`, `GET/DELETE /api/recompensas/{id}` | self, usuario, recompensas-del-usuario |
| Notificaciones | `POST/GET /api/notificaciones/usuario/{id}`, `GET /api/notificaciones/usuario/{id}/no-leidas`, `PUT /{id}/leida` | self, usuario, notificaciones-del-usuario y, si no esta leida, **marcar-leida** |
| Usuarios | `POST /api/usuarios/registro` (publico), `GET/PUT/DELETE /api/usuarios/{id}`, `GET /api/usuarios` | self, mascotas (CLIENTE), agenda (VETERINARIO), ventas, recompensas, notificaciones |

Los POST responden `201 Created` con el encabezado `Location` apuntando al recurso creado.

## Autorizacion por rol (SecurityConfig)

| Recurso | Sin autenticar | CLIENTE | VETERINARIO | ADMIN |
|---|---|---|---|---|
| `/v3/api-docs/**`, `/swagger-ui/**` | permitido | permitido | permitido | permitido |
| POST /api/usuarios/registro | permitido | permitido | permitido | permitido |
| /api/expedientes/** | 401 | 403 | permitido | permitido |
| GET /api/usuarios, DELETE /api/usuarios/** | 401 | 403 | 403 | permitido |
| POST/PUT/DELETE /api/productos/** | 401 | 403 | 403 | permitido |
| Resto de /api/** | 401 | permitido | permitido | permitido |

## Pruebas, cobertura y evidencia

```
mvnw.cmd clean verify
```
- Pruebas unitarias JUnit 5 + Mockito (sin MySQL) y pruebas de capa web (`@WebMvcTest`) de seguridad, enlaces HATEOAS y manejo de errores.
- Cobertura JaCoCo: `target/site/jacoco/index.html`; `verify` falla si LINE/METHOD < 80 % en las clases evaluadas.
- `ejecutar_s8_con_evidencia.bat` ejecuta las pruebas, levanta la API (perfil `dev`), exporta `openapi/api-docs.json` y `.yaml` y guarda ejemplos de respuestas HATEOAS en `evidencia/`.
- `postman/PetSalud_S8.postman_collection.json`: coleccion con tests automaticos (estado HTTP y presencia de enlaces HATEOAS). Tambien puede importarse el contrato directamente en Postman con *Import > Link* `http://localhost:8080/v3/api-docs`.

## Estructura relevante

- `config/OpenApiConfig` metadatos OpenAPI, esquema HTTP Basic y respuestas 401/403 comunes; `config/DatosDemo` datos del perfil `dev`.
- `hateoas/Enlaces` construccion de los enlaces con `linkTo(methodOn(...))`.
- `controller/*` endpoints anotados con `@Tag`, `@Operation`, `@ApiResponses` y `@Parameter`; `controller/ManejadorErrores` errores 400/409.
- `entity/*` modelos con `@Schema` (descripcion y ejemplo de cada campo).
