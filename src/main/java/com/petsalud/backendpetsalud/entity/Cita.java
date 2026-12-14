package com.petsalud.backendpetsalud.entity;


import jakarta.persistence.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Schema(description = "Cita veterinaria: atencion agendada para una mascota con un veterinario")
@Entity
@Table(name = "citas")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Cita {

    public static final String ESTADO_AGENDADA = "Agendada";
    public static final String ESTADO_CANCELADA = "Cancelada";
    public static final String ESTADO_COMPLETADA = "Completada";

    @Schema(description = "Identificador generado", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Schema(description = "Fecha y hora de la cita (ISO 8601)", example = "2026-12-15T10:30:00")
    private LocalDateTime fechaHora;

    @Schema(description = "Estado de la cita", example = "Agendada", allowableValues = {"Agendada", "Cancelada", "Completada"})
    private String estado; // Ejemplos: "Agendada", "Cancelada", "Completada"

    @Schema(description = "Motivo de la consulta", example = "Control anual y vacunas")
    private String motivo;

    // Relaciones
    @ManyToOne
    @JoinColumn(name = "mascota_id")
    private Mascota mascota;

    @ManyToOne
    @JoinColumn(name = "veterinario_id")
    private Usuario veterinario;

    // Reglas de dominio

    public static boolean esEstadoValido(String estado) {
        return ESTADO_AGENDADA.equals(estado) || ESTADO_CANCELADA.equals(estado) || ESTADO_COMPLETADA.equals(estado);
    }

    public boolean estaAgendada() {
        return ESTADO_AGENDADA.equals(estado);
    }

    /** Solo una cita Agendada puede cancelarse. */
    public void cancelar() {
        exigirAgendada("cancelar");
        estado = ESTADO_CANCELADA;
    }

    /** Solo una cita Agendada puede completarse. */
    public void completar() {
        exigirAgendada("completar");
        estado = ESTADO_COMPLETADA;
    }

    private void exigirAgendada(String accion) {
        if (!estaAgendada()) {
            throw new IllegalStateException("Solo se puede " + accion + " una cita en estado Agendada (estado actual: " + estado + ")");
        }
    }
}
