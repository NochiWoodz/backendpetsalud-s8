package com.petsalud.backendpetsalud.entity;


import jakarta.persistence.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Schema(description = "Producto de cuidado y bienestar animal disponible para la venta")
@Entity
@Table(name = "productos")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Producto {

    @Schema(description = "Identificador generado", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Schema(description = "Nombre del producto", example = "Alimento premium perro 15 kg")
    private String nombre;

    @Schema(description = "Descripcion", example = "Alimento seco para perros adultos")
    private String descripcion;

    @Schema(description = "Precio en pesos chilenos (no negativo)", example = "45990")
    private BigDecimal precio;

    @Schema(description = "Unidades disponibles", example = "25")
    private Integer stock;

    @Schema(description = "Categoria del producto", example = "Alimentos")
    private String categoria;

    // Reglas de dominio

    public boolean tieneStock() {
        return stock != null && stock > 0;
    }

    public boolean tienePrecioValido() {
        return precio != null && precio.signum() >= 0;
    }

    /** Descuenta una unidad de stock; falla si no hay unidades disponibles. */
    public void descontarStock() {
        if (!tieneStock()) {
            throw new IllegalStateException("El producto " + nombre + " no tiene stock disponible");
        }
        stock = stock - 1;
    }
}
