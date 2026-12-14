package com.petsalud.backendpetsalud.config;

import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Notificacion;
import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.entity.Recompensa;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.entity.Venta;
import com.petsalud.backendpetsalud.repository.CitaRepository;
import com.petsalud.backendpetsalud.repository.ExpedienteMedicoRepository;
import com.petsalud.backendpetsalud.repository.MascotaRepository;
import com.petsalud.backendpetsalud.repository.NotificacionRepository;
import com.petsalud.backendpetsalud.repository.ProductoRepository;
import com.petsalud.backendpetsalud.repository.RecompensaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import com.petsalud.backendpetsalud.repository.VentaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Datos de demostracion para el perfil "dev" (H2 en memoria): permite probar Swagger UI, HATEOAS y Postman
 * sin preparar datos a mano. NO se ejecuta con el perfil por defecto (MySQL).
 * Usuarios de prueba (solo desarrollo): admin@petsalud.cl / Admin123!, vet@petsalud.cl / Vet123!,
 * cliente@petsalud.cl / Cliente123!
 */
@Component
@Profile("dev")
public class DatosDemo implements CommandLineRunner {

    private final UsuarioRepository usuarios;
    private final MascotaRepository mascotas;
    private final CitaRepository citas;
    private final ExpedienteMedicoRepository expedientes;
    private final ProductoRepository productos;
    private final VentaRepository ventas;
    private final RecompensaRepository recompensas;
    private final NotificacionRepository notificaciones;
    private final PasswordEncoder encoder;

    public DatosDemo(UsuarioRepository usuarios, MascotaRepository mascotas, CitaRepository citas,
                     ExpedienteMedicoRepository expedientes, ProductoRepository productos, VentaRepository ventas,
                     RecompensaRepository recompensas, NotificacionRepository notificaciones, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.mascotas = mascotas;
        this.citas = citas;
        this.expedientes = expedientes;
        this.productos = productos;
        this.ventas = ventas;
        this.recompensas = recompensas;
        this.notificaciones = notificaciones;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        Usuario admin = usuarios.save(usuario("admin@petsalud.cl", "Admin123!", "Andrea", "Soto", Rol.ADMIN));
        Usuario vet = usuarios.save(usuario("vet@petsalud.cl", "Vet123!", "Valentina", "Pino", Rol.VETERINARIO));
        Usuario cliente = usuarios.save(usuario("cliente@petsalud.cl", "Cliente123!", "Camila", "Rojas", Rol.CLIENTE));

        Mascota ciro = mascotas.save(Mascota.builder().nombre("Ciro").especie("Perro").raza("Yorkshire")
                .fechaNacimiento(LocalDate.of(2020, 5, 10)).sexo("Macho").propietario(cliente).build());

        citas.save(Cita.builder().mascota(ciro).veterinario(vet).fechaHora(LocalDateTime.of(2026, 12, 20, 10, 30))
                .estado(Cita.ESTADO_AGENDADA).motivo("Control anual y vacunas").build());
        citas.save(Cita.builder().mascota(ciro).veterinario(vet).fechaHora(LocalDateTime.of(2026, 11, 5, 9, 0))
                .estado(Cita.ESTADO_COMPLETADA).motivo("Revision dental").build());

        expedientes.save(ExpedienteMedico.builder().mascota(ciro).veterinario(vet)
                .fecha(LocalDateTime.of(2026, 11, 5, 9, 40)).descripcion("Revision dental de rutina")
                .diagnostico("Sarro leve").tratamiento("Limpieza dental y control en 6 meses").build());

        Producto alimento = productos.save(Producto.builder().nombre("Alimento premium perro 15 kg")
                .descripcion("Alimento seco para perros adultos").precio(new BigDecimal("45990")).stock(25)
                .categoria("Alimentos").build());
        Producto antipulgas = productos.save(Producto.builder().nombre("Antipulgas en pipeta")
                .descripcion("Proteccion mensual contra pulgas y garrapatas").precio(new BigDecimal("8990")).stock(4)
                .categoria("Farmacia").build());

        Venta venta = Venta.builder().usuario(cliente).fecha(LocalDateTime.of(2026, 11, 5, 10, 0))
                .productos(new ArrayList<>(List.of(alimento, antipulgas))).build();
        venta.setTotal(venta.calcularTotal());
        ventas.save(venta);

        recompensas.save(Recompensa.builder().usuario(cliente).puntos(100).descripcion("Compra de alimento premium")
                .fecha(LocalDateTime.of(2026, 11, 5, 10, 5)).build());
        notificaciones.save(Notificacion.builder().usuario(cliente).tipo("Recordatorio")
                .mensaje("Recuerda la cita de control de Ciro el 20 de diciembre").fecha(LocalDateTime.of(2026, 12, 19, 9, 0))
                .leida(false).build());
    }

    private Usuario usuario(String email, String clave, String nombre, String apellido, Rol rol) {
        return Usuario.builder().email(email).password(encoder.encode(clave)).nombre(nombre).apellido(apellido)
                .telefono("+56911112222").direccion("Av. Los Aromos 123, Lago Verde").rol(rol).build();
    }
}
