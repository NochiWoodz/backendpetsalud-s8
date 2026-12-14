package com.petsalud.backendpetsalud.entity;

import jakarta.persistence.*;
import io.swagger.v3.oas.annotations.media.Schema;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDate;
import java.util.List;

@Schema(description = "Mascota registrada en la clinica; pertenece a un propietario con rol CLIENTE")
@Entity
@Table(name = "mascotas")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Mascota {

    @Schema(description = "Identificador generado", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Schema(description = "Nombre de la mascota", example = "Ciro")
    private String nombre;

    @Schema(description = "Especie", example = "Perro")
    private String especie;

    @Schema(description = "Raza", example = "Yorkshire")
    private String raza;

    @Schema(description = "Fecha de nacimiento (ISO 8601)", example = "2020-05-10")
    private LocalDate fechaNacimiento;

    @Schema(description = "Sexo", example = "Macho")
    private String sexo;

    // Relaciones
    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario propietario;

    @OneToMany(mappedBy = "mascota", cascade = CascadeType.ALL)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @JsonIgnore
    private List<Cita> citas;

    @OneToMany(mappedBy = "mascota", cascade = CascadeType.ALL)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @JsonIgnore
    private List<ExpedienteMedico> expedientesMedicos;

    // Reglas de dominio

    /** La mascota tiene un propietario registrado en el sistema (persistido, con id). */
    public boolean tienePropietario() {
        return propietario != null && propietario.getId() != null;
    }

    /** Datos minimos de la mascota: nombre y especie no nulos ni vacios. */
    public boolean tieneDatosValidos() {
        return nombre != null && !nombre.isBlank() && especie != null && !especie.isBlank();
    }

    /** Agrega una cita a la mascota manteniendo consistente la referencia inversa. */
    public void agregarCita(Cita cita) {
        if (citas == null) {
            citas = new java.util.ArrayList<>();
        }
        citas.add(cita);
        cita.setMascota(this);
    }

    /** Agrega un registro al expediente de la mascota manteniendo consistente la referencia inversa. */
    public void agregarExpediente(ExpedienteMedico registro) {
        if (expedientesMedicos == null) {
            expedientesMedicos = new java.util.ArrayList<>();
        }
        expedientesMedicos.add(registro);
        registro.setMascota(this);
    }
}
