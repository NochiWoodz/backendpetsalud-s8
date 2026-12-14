package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.service.MascotaService;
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
@RequestMapping("/api/mascotas")
@Tag(name = "Mascotas", description = "Registro y consulta de las mascotas de la clinica. Cada mascota enlaza a su propietario, sus citas y su expediente.")
public class MascotaController {

    @Autowired
    private MascotaService mascotaService;

    @Operation(summary = "Registrar una mascota",
            description = "El propietario debe existir y tener rol CLIENTE; la mascota requiere nombre y especie.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Mascota registrada; el encabezado Location apunta al recurso"),
            @ApiResponse(responseCode = "400", description = "Propietario inexistente, propietario sin rol CLIENTE o datos de la mascota invalidos")
    })
    @PostMapping("/propietario/{propietarioId}")
    public ResponseEntity<EntityModel<Mascota>> registrarMascota(
            @Parameter(description = "Identificador del propietario (usuario CLIENTE)", example = "3") @PathVariable Long propietarioId,
            @RequestBody Mascota mascota) {
        Mascota nuevaMascota = mascotaService.registrarMascota(mascota, propietarioId);
        EntityModel<Mascota> modelo = Enlaces.de(nuevaMascota);
        return ResponseEntity.created(modelo.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(modelo);
    }

    @Operation(summary = "Obtener una mascota por id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mascota encontrada, con enlaces HATEOAS"),
            @ApiResponse(responseCode = "404", description = "No existe una mascota con ese id", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Mascota>> obtenerMascotaPorId(
            @Parameter(description = "Identificador de la mascota", example = "1") @PathVariable Long id) {
        return mascotaService.obtenerMascotaPorId(id)
                .map(mascota -> ResponseEntity.ok(Enlaces.de(mascota)))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Actualizar los datos de una mascota")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mascota actualizada"),
            @ApiResponse(responseCode = "400", description = "Mascota inexistente o datos invalidos")
    })
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Mascota>> actualizarMascota(
            @Parameter(description = "Identificador de la mascota", example = "1") @PathVariable Long id,
            @RequestBody Mascota mascota) {
        Mascota mascotaActualizada = mascotaService.actualizarMascota(id, mascota);
        return ResponseEntity.ok(Enlaces.de(mascotaActualizada));
    }

    @Operation(summary = "Eliminar una mascota")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Mascota eliminada")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarMascota(
            @Parameter(description = "Identificador de la mascota", example = "1") @PathVariable Long id) {
        mascotaService.eliminarMascota(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Listar las mascotas de un propietario")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mascotas del propietario")
    })
    @GetMapping("/propietario/{propietarioId}")
    public ResponseEntity<CollectionModel<EntityModel<Mascota>>> listarMascotasPorPropietario(
            @Parameter(description = "Identificador del propietario", example = "3") @PathVariable Long propietarioId) {
        List<Mascota> mascotas = mascotaService.listarMascotasPorPropietario(propietarioId);
        return ResponseEntity.ok(Enlaces.mascotas(mascotas,
                linkTo(methodOn(MascotaController.class).listarMascotasPorPropietario(propietarioId)).withSelfRel()));
    }
}
