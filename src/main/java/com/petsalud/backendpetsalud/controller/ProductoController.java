package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.service.ProductoService;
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
@RequestMapping("/api/productos")
@Tag(name = "Productos", description = "Catalogo de productos para el cuidado animal. Lectura para usuarios autenticados; crear, modificar y eliminar solo ADMIN.")
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    @Operation(summary = "Agregar un producto al catalogo", description = "Solo ADMIN. El precio no puede ser negativo.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Producto creado; el encabezado Location apunta al recurso"),
            @ApiResponse(responseCode = "400", description = "Datos del producto invalidos")
    })
    @PostMapping
    public ResponseEntity<EntityModel<Producto>> agregarProducto(@RequestBody Producto producto) {
        Producto nuevoProducto = productoService.agregarProducto(producto);
        EntityModel<Producto> modelo = Enlaces.de(nuevoProducto);
        return ResponseEntity.created(modelo.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(modelo);
    }

    @Operation(summary = "Obtener un producto por id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto encontrado, con enlaces a su categoria y al catalogo"),
            @ApiResponse(responseCode = "404", description = "No existe un producto con ese id", content = @io.swagger.v3.oas.annotations.media.Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Producto>> obtenerProductoPorId(
            @Parameter(description = "Identificador del producto", example = "1") @PathVariable Long id) {
        return productoService.obtenerProductoPorId(id)
                .map(producto -> ResponseEntity.ok(Enlaces.de(producto)))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Actualizar un producto", description = "Solo ADMIN.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto actualizado"),
            @ApiResponse(responseCode = "400", description = "Producto inexistente o datos invalidos")
    })
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Producto>> actualizarProducto(
            @Parameter(description = "Identificador del producto", example = "1") @PathVariable Long id,
            @RequestBody Producto producto) {
        Producto productoActualizado = productoService.actualizarProducto(id, producto);
        return ResponseEntity.ok(Enlaces.de(productoActualizado));
    }

    @Operation(summary = "Eliminar un producto", description = "Solo ADMIN.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Producto eliminado")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarProducto(
            @Parameter(description = "Identificador del producto", example = "1") @PathVariable Long id) {
        productoService.eliminarProducto(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Listar el catalogo completo de productos")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Coleccion de productos con enlaces HATEOAS")
    })
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<Producto>>> listarProductos() {
        return ResponseEntity.ok(Enlaces.productos(productoService.listarProductos(),
                linkTo(methodOn(ProductoController.class).listarProductos()).withSelfRel()));
    }

    @Operation(summary = "Listar productos de una categoria")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Productos de la categoria")
    })
    @GetMapping("/categoria")
    public ResponseEntity<CollectionModel<EntityModel<Producto>>> listarProductosPorCategoria(
            @Parameter(description = "Categoria del producto", example = "Alimentos") @RequestParam String categoria) {
        List<Producto> productos = productoService.listarProductosPorCategoria(categoria);
        return ResponseEntity.ok(Enlaces.productos(productos,
                linkTo(methodOn(ProductoController.class).listarProductosPorCategoria(categoria)).withSelfRel()));
    }

    @Operation(summary = "Listar productos con stock bajo", description = "Productos cuyo stock es menor al umbral indicado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Productos bajo el umbral")
    })
    @GetMapping("/stock-bajo")
    public ResponseEntity<CollectionModel<EntityModel<Producto>>> listarProductosConStockBajo(
            @Parameter(description = "Umbral de stock", example = "10") @RequestParam Integer cantidad) {
        List<Producto> productos = productoService.listarProductosConStockBajo(cantidad);
        return ResponseEntity.ok(Enlaces.productos(productos,
                linkTo(methodOn(ProductoController.class).listarProductosConStockBajo(cantidad)).withSelfRel()));
    }
}
