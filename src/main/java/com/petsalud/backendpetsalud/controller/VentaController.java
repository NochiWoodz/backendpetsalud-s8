package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Venta;
import com.petsalud.backendpetsalud.service.VentaService;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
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
@RequestMapping("/api/ventas")
@Tag(name = "Ventas", description = "Registro de ventas de productos. Cada venta enlaza a su usuario y a los productos vendidos.")
public class VentaController {

    @Autowired
    private VentaService ventaService;

    @Operation(summary = "Registrar una venta",
            description = "Solo usuarios con rol ADMIN o CLIENTE pueden vender. El cuerpo es la lista de ids de productos; todos deben existir y tener stock, y el total se calcula en el servidor.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Venta registrada; el encabezado Location apunta al recurso"),
            @ApiResponse(responseCode = "400", description = "Usuario o producto inexistente, usuario sin permiso para vender o producto sin stock")
    })
    @PostMapping
    public ResponseEntity<EntityModel<Venta>> realizarVenta(
            @Parameter(description = "Identificador del usuario que registra la venta", example = "3") @RequestParam Long usuarioId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Ids de los productos a vender",
                    content = @io.swagger.v3.oas.annotations.media.Content(
                            array = @ArraySchema(schema = @Schema(type = "integer", format = "int64")),
                            examples = @ExampleObject(name = "dos productos", value = "[1, 2]")))
            @RequestBody List<Long> productosIds) {
        Venta nuevaVenta = ventaService.realizarVenta(usuarioId, productosIds);
        EntityModel<Venta> modelo = Enlaces.de(nuevaVenta);
        return ResponseEntity.created(modelo.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(modelo);
    }

    @Operation(summary = "Obtener una venta por id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Venta encontrada, con enlaces al usuario y a cada producto"),
            @ApiResponse(responseCode = "404", description = "No existe una venta con ese id", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Venta>> obtenerVentaPorId(
            @Parameter(description = "Identificador de la venta", example = "1") @PathVariable Long id) {
        return ventaService.obtenerVentaPorId(id)
                .map(venta -> ResponseEntity.ok(Enlaces.de(venta)))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Listar las ventas de un usuario")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ventas del usuario")
    })
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<CollectionModel<EntityModel<Venta>>> listarVentasPorUsuario(
            @Parameter(description = "Identificador del usuario", example = "3") @PathVariable Long usuarioId) {
        List<Venta> ventas = ventaService.listarVentasPorUsuario(usuarioId);
        return ResponseEntity.ok(Enlaces.ventas(ventas,
                linkTo(methodOn(VentaController.class).listarVentasPorUsuario(usuarioId)).withSelfRel()));
    }

    @Operation(summary = "Listar todas las ventas")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Coleccion de ventas con enlaces HATEOAS")
    })
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<Venta>>> listarTodasLasVentas() {
        return ResponseEntity.ok(Enlaces.ventas(ventaService.listarTodasLasVentas(),
                linkTo(methodOn(VentaController.class).listarTodasLasVentas()).withSelfRel()));
    }
}
