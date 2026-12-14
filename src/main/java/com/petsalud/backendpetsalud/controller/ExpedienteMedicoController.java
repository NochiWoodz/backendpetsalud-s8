package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import com.petsalud.backendpetsalud.service.ExpedienteMedicoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.petsalud.backendpetsalud.hateoas.Enlaces;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/expedientes")
@Tag(name = "Expedientes medicos", description = "Diagnosticos, tratamientos y observaciones de cada mascota. Acceso restringido a los roles VETERINARIO y ADMIN.")
public class ExpedienteMedicoController {

    @Autowired
    private ExpedienteMedicoService expedienteMedicoService;

    @Operation(summary = "Listar todos los expedientes",
            description = "Devuelve todos los registros medicos. Solo VETERINARIO y ADMIN.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Coleccion de registros medicos con enlaces HATEOAS")
    })
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<ExpedienteMedico>>> listarTodosLosRegistros() {
        return ResponseEntity.ok(Enlaces.registros(expedienteMedicoService.listarTodosLosRegistros(),
                linkTo(methodOn(ExpedienteMedicoController.class).listarTodosLosRegistros()).withSelfRel()));
    }

    @Operation(summary = "Agregar un registro al expediente de una mascota",
            description = "El autor debe ser un usuario con rol VETERINARIO y el registro debe incluir descripcion, diagnostico y tratamiento. La fecha la asigna el servidor.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Registro creado; el encabezado Location apunta al recurso"),
            @ApiResponse(responseCode = "400", description = "Mascota o veterinario inexistente, autor sin rol VETERINARIO o registro incompleto")
    })
    @PostMapping
    public ResponseEntity<EntityModel<ExpedienteMedico>> agregarRegistro(
            @Parameter(description = "Identificador de la mascota", example = "1") @RequestParam Long mascotaId,
            @Parameter(description = "Identificador del veterinario autor", example = "2") @RequestParam Long veterinarioId,
            @RequestBody ExpedienteMedico registro) {
        ExpedienteMedico nuevoRegistro = expedienteMedicoService.agregarRegistro(mascotaId, veterinarioId, registro);
        EntityModel<ExpedienteMedico> modelo = Enlaces.de(nuevoRegistro);
        return ResponseEntity.created(modelo.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(modelo);
    }

    @Operation(summary = "Obtener un registro medico por id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Registro encontrado, con enlaces a la mascota y al veterinario"),
            @ApiResponse(responseCode = "404", description = "No existe un registro con ese id", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<ExpedienteMedico>> obtenerRegistroPorId(
            @Parameter(description = "Identificador del registro", example = "1") @PathVariable Long id) {
        return expedienteMedicoService.obtenerRegistroPorId(id)
                .map(registro -> ResponseEntity.ok(Enlaces.de(registro)))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Listar el expediente completo de una mascota")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Registros medicos de la mascota")
    })
    @GetMapping("/mascota/{mascotaId}")
    public ResponseEntity<CollectionModel<EntityModel<ExpedienteMedico>>> listarRegistrosPorMascota(
            @Parameter(description = "Identificador de la mascota", example = "1") @PathVariable Long mascotaId) {
        List<ExpedienteMedico> registros = expedienteMedicoService.listarRegistrosPorMascota(mascotaId);
        return ResponseEntity.ok(Enlaces.registros(registros,
                linkTo(methodOn(ExpedienteMedicoController.class).listarRegistrosPorMascota(mascotaId)).withSelfRel()));
    }

    @Operation(summary = "Eliminar un registro medico")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Registro eliminado")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarRegistro(
            @Parameter(description = "Identificador del registro", example = "1") @PathVariable Long id) {
        expedienteMedicoService.eliminarRegistro(id);
        return ResponseEntity.noContent().build();
    }
}
