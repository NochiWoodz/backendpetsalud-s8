package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.service.CitaService;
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

import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/citas")
@Tag(name = "Citas", description = "Agendamiento y seguimiento de citas veterinarias. Cada cita enlaza a su mascota, su veterinario y su expediente.")
public class CitaController {

    @Autowired
    private CitaService citaService;

    @Operation(summary = "Listar todas las citas",
            description = "Devuelve todas las citas registradas. Cada elemento incluye enlaces HATEOAS (self, mascota, veterinario, expediente y, si esta Agendada, completar/cancelar).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Coleccion de citas (puede estar vacia)")
    })
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<Cita>>> listarTodasLasCitas() {
        return ResponseEntity.ok(Enlaces.citas(citaService.listarTodasLasCitas(),
                linkTo(methodOn(CitaController.class).listarTodasLasCitas()).withSelfRel()));
    }

    @Operation(summary = "Agendar una cita",
            description = "Crea una cita en estado Agendada. El usuario indicado debe tener rol VETERINARIO y no puede tener otra cita no cancelada en el mismo horario.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Cita creada; el encabezado Location apunta al recurso"),
            @ApiResponse(responseCode = "400", description = "Mascota o veterinario inexistente, usuario sin rol VETERINARIO, mascota sin propietario, horario ocupado o fecha con formato invalido")
    })
    @PostMapping
    public ResponseEntity<EntityModel<Cita>> agendarCita(
            @Parameter(description = "Identificador de la mascota", example = "1") @RequestParam Long mascotaId,
            @Parameter(description = "Identificador del veterinario (usuario con rol VETERINARIO)", example = "2") @RequestParam Long veterinarioId,
            @Parameter(description = "Fecha y hora en formato ISO 8601", example = "2026-12-20T10:30:00") @RequestParam String fechaHora,
            @Parameter(description = "Motivo de la consulta", example = "Control anual y vacunas") @RequestParam String motivo) {
        LocalDateTime fechaHoraParsed = LocalDateTime.parse(fechaHora);
        Cita nuevaCita = citaService.agendarCita(mascotaId, veterinarioId, fechaHoraParsed, motivo);
        EntityModel<Cita> modelo = Enlaces.de(nuevaCita);
        return ResponseEntity.created(modelo.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(modelo);
    }

    @Operation(summary = "Obtener una cita por id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cita encontrada, con sus enlaces HATEOAS"),
            @ApiResponse(responseCode = "404", description = "No existe una cita con ese id", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Cita>> obtenerCitaPorId(
            @Parameter(description = "Identificador de la cita", example = "1") @PathVariable Long id) {
        return citaService.obtenerCitaPorId(id)
                .map(cita -> ResponseEntity.ok(Enlaces.de(cita)))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Actualizar el estado de una cita",
            description = "Estados validos: Agendada, Cancelada y Completada.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cita actualizada"),
            @ApiResponse(responseCode = "400", description = "Estado invalido o cita inexistente")
    })
    @PutMapping("/{id}/estado")
    public ResponseEntity<EntityModel<Cita>> actualizarEstadoCita(
            @Parameter(description = "Identificador de la cita", example = "1") @PathVariable Long id,
            @Parameter(description = "Nuevo estado", example = "Completada") @RequestParam String estado) {
        Cita citaActualizada = citaService.actualizarEstadoCita(id, estado);
        return ResponseEntity.ok(Enlaces.de(citaActualizada));
    }

    @Operation(summary = "Cancelar (eliminar) una cita")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Cita eliminada")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelarCita(
            @Parameter(description = "Identificador de la cita", example = "1") @PathVariable Long id) {
        citaService.cancelarCita(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Listar las citas de una mascota")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Citas de la mascota")
    })
    @GetMapping("/mascota/{mascotaId}")
    public ResponseEntity<CollectionModel<EntityModel<Cita>>> listarCitasPorMascota(
            @Parameter(description = "Identificador de la mascota", example = "1") @PathVariable Long mascotaId) {
        List<Cita> citas = citaService.listarCitasPorMascota(mascotaId);
        return ResponseEntity.ok(Enlaces.citas(citas,
                linkTo(methodOn(CitaController.class).listarCitasPorMascota(mascotaId)).withSelfRel()));
    }

    @Operation(summary = "Listar la agenda de un veterinario")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Citas asignadas al veterinario")
    })
    @GetMapping("/veterinario/{veterinarioId}")
    public ResponseEntity<CollectionModel<EntityModel<Cita>>> listarCitasPorVeterinario(
            @Parameter(description = "Identificador del veterinario", example = "2") @PathVariable Long veterinarioId) {
        List<Cita> citas = citaService.listarCitasPorVeterinario(veterinarioId);
        return ResponseEntity.ok(Enlaces.citas(citas,
                linkTo(methodOn(CitaController.class).listarCitasPorVeterinario(veterinarioId)).withSelfRel()));
    }

    @Operation(summary = "Listar citas entre dos fechas")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Citas dentro del rango"),
            @ApiResponse(responseCode = "400", description = "Fecha con formato invalido")
    })
    @GetMapping("/entre-fechas")
    public ResponseEntity<CollectionModel<EntityModel<Cita>>> listarCitasEntreFechas(
            @Parameter(description = "Inicio del rango (ISO 8601)", example = "2026-12-01T00:00:00") @RequestParam String inicio,
            @Parameter(description = "Fin del rango (ISO 8601)", example = "2026-12-31T23:59:59") @RequestParam String fin) {
        LocalDateTime inicioParsed = LocalDateTime.parse(inicio);
        LocalDateTime finParsed = LocalDateTime.parse(fin);
        List<Cita> citas = citaService.listarCitasEntreFechas(inicioParsed, finParsed);
        return ResponseEntity.ok(Enlaces.citas(citas,
                linkTo(methodOn(CitaController.class).listarCitasEntreFechas(inicio, fin)).withSelfRel()));
    }
}
