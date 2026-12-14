package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Recompensa;
import com.petsalud.backendpetsalud.service.RecompensaService;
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
@RequestMapping("/api/recompensas")
@Tag(name = "Recompensas", description = "Puntos de lealtad acumulados por los usuarios.")
public class RecompensaController {

    @Autowired
    private RecompensaService recompensaService;

    @Operation(summary = "Agregar una recompensa a un usuario")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Recompensa registrada; el encabezado Location apunta al recurso"),
            @ApiResponse(responseCode = "400", description = "Usuario inexistente")
    })
    @PostMapping("/usuario/{usuarioId}")
    public ResponseEntity<EntityModel<Recompensa>> agregarRecompensa(
            @Parameter(description = "Identificador del usuario", example = "3") @PathVariable Long usuarioId,
            @RequestBody Recompensa recompensa) {
        Recompensa nuevaRecompensa = recompensaService.agregarRecompensa(usuarioId, recompensa);
        EntityModel<Recompensa> modelo = Enlaces.de(nuevaRecompensa);
        return ResponseEntity.created(modelo.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(modelo);
    }

    @Operation(summary = "Obtener una recompensa por id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Recompensa encontrada, con enlaces al usuario"),
            @ApiResponse(responseCode = "404", description = "No existe una recompensa con ese id", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Recompensa>> obtenerRecompensaPorId(
            @Parameter(description = "Identificador de la recompensa", example = "1") @PathVariable Long id) {
        return recompensaService.obtenerRecompensaPorId(id)
                .map(recompensa -> ResponseEntity.ok(Enlaces.de(recompensa)))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Listar las recompensas de un usuario")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Recompensas del usuario")
    })
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<CollectionModel<EntityModel<Recompensa>>> listarRecompensasPorUsuario(
            @Parameter(description = "Identificador del usuario", example = "3") @PathVariable Long usuarioId) {
        List<Recompensa> recompensas = recompensaService.listarRecompensasPorUsuario(usuarioId);
        return ResponseEntity.ok(Enlaces.recompensas(recompensas,
                linkTo(methodOn(RecompensaController.class).listarRecompensasPorUsuario(usuarioId)).withSelfRel()));
    }

    @Operation(summary = "Eliminar una recompensa")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Recompensa eliminada")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarRecompensa(
            @Parameter(description = "Identificador de la recompensa", example = "1") @PathVariable Long id) {
        recompensaService.eliminarRecompensa(id);
        return ResponseEntity.noContent().build();
    }
}
