package com.petsalud.backendpetsalud.entity;


import jakarta.persistence.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Schema(description = "Puntos de lealtad acumulados por un usuario")
@Entity
@Table(name = "recompensas")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Recompensa {

    @Schema(description = "Identificador generado", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Schema(description = "Puntos otorgados", example = "100")
    private Integer puntos;

    @Schema(description = "Motivo de la recompensa", example = "Compra de alimento premium")
    private String descripcion;

    @Schema(description = "Fecha de la recompensa (ISO 8601)", example = "2026-12-15T11:05:00")
    private LocalDateTime fecha;

    // Relaciones
    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;
}
