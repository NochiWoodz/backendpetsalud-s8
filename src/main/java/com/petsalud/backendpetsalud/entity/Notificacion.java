package com.petsalud.backendpetsalud.entity;


import jakarta.persistence.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Schema(description = "Notificacion personalizada para un usuario")
@Entity
@Table(name = "notificaciones")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Notificacion {

    @Schema(description = "Identificador generado", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Schema(description = "Texto de la notificacion", example = "Recuerda tu cita de control el 15 de diciembre")
    private String mensaje;

    @Schema(description = "Tipo de notificacion", example = "Recordatorio", allowableValues = {"Promoción", "Recordatorio", "Evento"})
    private String tipo; // Ejemplos: "Promoción", "Recordatorio", "Evento"

    @Schema(description = "Fecha de la notificacion (ISO 8601)", example = "2026-12-14T09:00:00")
    private LocalDateTime fecha;

    @Schema(description = "Indica si ya fue leida", example = "false")
    private Boolean leida;

    // Relaciones
    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;
}
