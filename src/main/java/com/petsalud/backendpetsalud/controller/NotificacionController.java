package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Notificacion;
import com.petsalud.backendpetsalud.service.NotificacionService;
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
@RequestMapping("/api/notificaciones")
@Tag(name = "Notificaciones", description = "Notificaciones personalizadas para clientes y veterinarios.")
public class NotificacionController {

    @Autowired
    private NotificacionService notificacionService;

    @Operation(summary = "Enviar una notificacion a un usuario")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Notificacion creada; el encabezado Location apunta al recurso"),
            @ApiResponse(responseCode = "400", description = "Usuario inexistente")
    })
    @PostMapping("/usuario/{usuarioId}")
    public ResponseEntity<EntityModel<Notificacion>> enviarNotificacion(
            @Parameter(description = "Identificador del usuario destinatario", example = "3") @PathVariable Long usuarioId,
            @RequestBody Notificacion notificacion) {
        Notificacion nuevaNotificacion = notificacionService.enviarNotificacion(usuarioId, notificacion);
        EntityModel<Notificacion> modelo = Enlaces.de(nuevaNotificacion);
        return ResponseEntity.created(modelo.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(modelo);
    }

    @Operation(summary = "Obtener una notificacion por id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Notificacion encontrada; si no esta leida incluye el enlace marcar-leida"),
            @ApiResponse(responseCode = "404", description = "No existe una notificacion con ese id", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Notificacion>> obtenerNotificacionPorId(
            @Parameter(description = "Identificador de la notificacion", example = "1") @PathVariable Long id) {
        return notificacionService.obtenerNotificacionPorId(id)
                .map(notificacion -> ResponseEntity.ok(Enlaces.de(notificacion)))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Listar las notificaciones de un usuario")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Notificaciones del usuario")
    })
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<CollectionModel<EntityModel<Notificacion>>> listarNotificacionesPorUsuario(
            @Parameter(description = "Identificador del usuario", example = "3") @PathVariable Long usuarioId) {
        List<Notificacion> notificaciones = notificacionService.listarNotificacionesPorUsuario(usuarioId);
        return ResponseEntity.ok(Enlaces.notificaciones(notificaciones,
                linkTo(methodOn(NotificacionController.class).listarNotificacionesPorUsuario(usuarioId)).withSelfRel()));
    }

    @Operation(summary = "Listar las notificaciones no leidas de un usuario")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Notificaciones pendientes de lectura")
    })
    @GetMapping("/usuario/{usuarioId}/no-leidas")
    public ResponseEntity<CollectionModel<EntityModel<Notificacion>>> listarNotificacionesNoLeidas(
            @Parameter(description = "Identificador del usuario", example = "3") @PathVariable Long usuarioId) {
        List<Notificacion> notificaciones = notificacionService.listarNotificacionesNoLeidas(usuarioId);
        return ResponseEntity.ok(Enlaces.notificaciones(notificaciones,
                linkTo(methodOn(NotificacionController.class).listarNotificacionesNoLeidas(usuarioId)).withSelfRel()));
    }

    @Operation(summary = "Marcar una notificacion como leida")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Notificacion marcada como leida")
    })
    @PutMapping("/{id}/leida")
    public ResponseEntity<Void> marcarComoLeida(
            @Parameter(description = "Identificador de la notificacion", example = "1") @PathVariable Long id) {
        notificacionService.marcarComoLeida(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Eliminar una notificacion")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Notificacion eliminada")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarNotificacion(
            @Parameter(description = "Identificador de la notificacion", example = "1") @PathVariable Long id) {
        notificacionService.eliminarNotificacion(id);
        return ResponseEntity.noContent().build();
    }
}
