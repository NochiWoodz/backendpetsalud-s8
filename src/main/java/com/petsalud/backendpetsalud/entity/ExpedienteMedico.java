package com.petsalud.backendpetsalud.entity;


import jakarta.persistence.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Schema(description = "Registro del expediente medico de una mascota, emitido por un veterinario")
@Entity
@Table(name = "expedientes_medicos")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExpedienteMedico {

    @Schema(description = "Identificador generado", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Schema(description = "Fecha del registro (la asigna el servidor)", example = "2026-12-15T10:45:00", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime fecha;

    @Schema(description = "Descripcion de la atencion", example = "Control de rutina")
    private String descripcion;

    @Schema(description = "Diagnostico del veterinario", example = "Paciente sano")
    private String diagnostico;

    @Schema(description = "Tratamiento indicado", example = "Vacuna anual")
    private String tratamiento;

    // Relaciones
    @ManyToOne
    @JoinColumn(name = "mascota_id")
    private Mascota mascota;

    @ManyToOne
    @JoinColumn(name = "veterinario_id")
    private Usuario veterinario;

    // Reglas de dominio

    /** Registro completo: descripcion, diagnostico y tratamiento con texto, y mascota y veterinario asociados. */
    public boolean estaCompleto() {
        return tieneTexto(descripcion) && tieneTexto(diagnostico) && tieneTexto(tratamiento)
                && mascota != null && veterinario != null;
    }

    /** El registro fue emitido por un usuario con rol VETERINARIO. */
    public boolean fueRegistradoPorVeterinario() {
        return veterinario != null && veterinario.esVeterinario();
    }

    private static boolean tieneTexto(String valor) {
        return valor != null && !valor.isBlank();
    }
}
