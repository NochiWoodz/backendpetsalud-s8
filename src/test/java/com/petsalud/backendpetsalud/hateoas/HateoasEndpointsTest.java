package com.petsalud.backendpetsalud.hateoas;

import com.petsalud.backendpetsalud.controller.CitaController;
import com.petsalud.backendpetsalud.controller.ExpedienteMedicoController;
import com.petsalud.backendpetsalud.controller.MascotaController;
import com.petsalud.backendpetsalud.controller.ProductoController;
import com.petsalud.backendpetsalud.controller.VentaController;
import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.entity.Venta;
import com.petsalud.backendpetsalud.security.SecurityConfig;
import com.petsalud.backendpetsalud.security.UsuarioDetailsService;
import com.petsalud.backendpetsalud.service.CitaService;
import com.petsalud.backendpetsalud.service.ExpedienteMedicoService;
import com.petsalud.backendpetsalud.service.MascotaService;
import com.petsalud.backendpetsalud.service.ProductoService;
import com.petsalud.backendpetsalud.service.VentaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Valida los enlaces HATEOAS (_links) y el manejo de errores de la API sin base de datos:
 * capa web real (controladores + SecurityConfig + ManejadorErrores) con servicios simulados.
 */
@WebMvcTest(controllers = {CitaController.class, MascotaController.class, ExpedienteMedicoController.class,
        ProductoController.class, VentaController.class})
@Import(SecurityConfig.class)
@WithMockUser(authorities = "ADMIN")
class HateoasEndpointsTest {

    private static final String HAL = "application/hal+json";

    @Autowired
    private MockMvc mvc;

    @MockBean
    private UsuarioDetailsService usuarioDetailsService;
    @MockBean
    private CitaService citaService;
    @MockBean
    private MascotaService mascotaService;
    @MockBean
    private ExpedienteMedicoService expedienteMedicoService;
    @MockBean
    private ProductoService productoService;
    @MockBean
    private VentaService ventaService;

    private Usuario cliente;
    private Usuario veterinario;
    private Mascota mascota;

    @BeforeEach
    void setUp() {
        cliente = Usuario.builder().id(3L).email("cliente@petsalud.cl").nombre("Camila").rol(Rol.CLIENTE).build();
        veterinario = Usuario.builder().id(2L).email("vet@petsalud.cl").nombre("Vale").rol(Rol.VETERINARIO).build();
        mascota = Mascota.builder().id(5L).nombre("Ciro").especie("Perro").propietario(cliente).build();
    }

    private Cita cita(Long id, String estado) {
        return Cita.builder().id(id).estado(estado).motivo("Control").fechaHora(LocalDateTime.of(2026, 12, 20, 10, 30))
                .mascota(mascota).veterinario(veterinario).build();
    }

    // ---------- Cita ----------

    @Test
    @DisplayName("obtenerCita_agendada_incluyeEnlacesDeNavegacionYAcciones")
    void obtenerCita_agendada_incluyeEnlacesDeNavegacionYAcciones() throws Exception {
        when(citaService.obtenerCitaPorId(1L)).thenReturn(Optional.of(cita(1L, Cita.ESTADO_AGENDADA)));

        mvc.perform(get("/api/citas/1").accept(HAL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("Agendada"))
                .andExpect(jsonPath("$._links.self.href", endsWith("/api/citas/1")))
                .andExpect(jsonPath("$._links.mascota.href", endsWith("/api/mascotas/5")))
                .andExpect(jsonPath("$._links.veterinario.href", endsWith("/api/usuarios/2")))
                .andExpect(jsonPath("$._links.expediente.href", endsWith("/api/expedientes/mascota/5")))
                .andExpect(jsonPath("$._links.completar.href", containsString("/api/citas/1/estado")))
                .andExpect(jsonPath("$._links.cancelar.href", endsWith("/api/citas/1")));
    }

    @Test
    @DisplayName("obtenerCita_completada_noOfreceAccionesDeCambioDeEstado")
    void obtenerCita_completada_noOfreceAccionesDeCambioDeEstado() throws Exception {
        when(citaService.obtenerCitaPorId(2L)).thenReturn(Optional.of(cita(2L, Cita.ESTADO_COMPLETADA)));

        mvc.perform(get("/api/citas/2").accept(HAL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href", endsWith("/api/citas/2")))
                .andExpect(jsonPath("$._links.cancelar").doesNotExist())
                .andExpect(jsonPath("$._links.completar").doesNotExist());
    }

    @Test
    @DisplayName("obtenerCita_sinMascotaNiVeterinario_soloEnlazaASiMisma")
    void obtenerCita_sinMascotaNiVeterinario_soloEnlazaASiMisma() throws Exception {
        Cita huerfana = Cita.builder().id(7L).estado(Cita.ESTADO_COMPLETADA).build();
        when(citaService.obtenerCitaPorId(7L)).thenReturn(Optional.of(huerfana));

        mvc.perform(get("/api/citas/7").accept(HAL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href", endsWith("/api/citas/7")))
                .andExpect(jsonPath("$._links.mascota").doesNotExist())
                .andExpect(jsonPath("$._links.veterinario").doesNotExist());
    }

    @Test
    @DisplayName("listarCitas_devuelveColeccionConEnlacesPorElemento")
    void listarCitas_devuelveColeccionConEnlacesPorElemento() throws Exception {
        when(citaService.listarTodasLasCitas()).thenReturn(List.of(cita(1L, Cita.ESTADO_AGENDADA), cita(2L, Cita.ESTADO_COMPLETADA)));

        mvc.perform(get("/api/citas").accept(HAL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href", endsWith("/api/citas")))
                .andExpect(content().string(containsString("_embedded")))
                .andExpect(content().string(containsString("/api/citas/1")))
                .andExpect(content().string(containsString("/api/citas/2")));
    }

    @Test
    @DisplayName("agendarCita_responde201ConHeaderLocationYEnlaces")
    void agendarCita_responde201ConHeaderLocationYEnlaces() throws Exception {
        when(citaService.agendarCita(eq(5L), eq(2L), any(), eq("Control"))).thenReturn(cita(9L, Cita.ESTADO_AGENDADA));

        mvc.perform(post("/api/citas").accept(HAL)
                        .param("mascotaId", "5").param("veterinarioId", "2")
                        .param("fechaHora", "2026-12-20T10:30:00").param("motivo", "Control"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/citas/9")))
                .andExpect(jsonPath("$._links.self.href", endsWith("/api/citas/9")));
    }

    @Test
    @DisplayName("obtenerCita_inexistente_responde404")
    void obtenerCita_inexistente_responde404() throws Exception {
        mvc.perform(get("/api/citas/99").accept(HAL)).andExpect(status().isNotFound());
    }

    // ---------- manejo de errores ----------

    @Test
    @DisplayName("estadoInvalido_responde400ConProblemDetail")
    void estadoInvalido_responde400ConProblemDetail() throws Exception {
        when(citaService.actualizarEstadoCita(1L, "Inventado")).thenThrow(new IllegalArgumentException("Estado de cita invalido: Inventado"));

        mvc.perform(put("/api/citas/1/estado").param("estado", "Inventado"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Estado de cita invalido: Inventado"));
    }

    @Test
    @DisplayName("fechaConFormatoInvalido_responde400")
    void fechaConFormatoInvalido_responde400() throws Exception {
        mvc.perform(get("/api/citas/entre-fechas").param("inicio", "ayer").param("fin", "hoy"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("conflictoDeEstado_responde409")
    void conflictoDeEstado_responde409() throws Exception {
        when(citaService.actualizarEstadoCita(1L, "Cancelada")).thenThrow(new IllegalStateException("La cita ya fue completada"));

        mvc.perform(put("/api/citas/1/estado").param("estado", "Cancelada"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("La cita ya fue completada"));
    }

    // ---------- Mascota ----------

    @Test
    @DisplayName("obtenerMascota_enlazaAPropietarioCitasYExpediente")
    void obtenerMascota_enlazaAPropietarioCitasYExpediente() throws Exception {
        when(mascotaService.obtenerMascotaPorId(5L)).thenReturn(Optional.of(mascota));

        mvc.perform(get("/api/mascotas/5").accept(HAL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Ciro"))
                .andExpect(jsonPath("$._links.self.href", endsWith("/api/mascotas/5")))
                .andExpect(jsonPath("$._links.propietario.href", endsWith("/api/usuarios/3")))
                .andExpect(jsonPath("$._links.citas.href", endsWith("/api/citas/mascota/5")))
                .andExpect(jsonPath("$._links.expediente.href", endsWith("/api/expedientes/mascota/5")))
                .andExpect(jsonPath("$._links['mascotas-del-propietario'].href", endsWith("/api/mascotas/propietario/3")));
    }

    @Test
    @DisplayName("obtenerMascota_noExponeRelacionesInversasEnElJson")
    void obtenerMascota_noExponeRelacionesInversasEnElJson() throws Exception {
        mascota.setCitas(List.of(cita(1L, Cita.ESTADO_AGENDADA)));
        when(mascotaService.obtenerMascotaPorId(5L)).thenReturn(Optional.of(mascota));

        // Sin @JsonIgnore la serializacion Mascota -> Cita -> Mascota seria un bucle infinito
        mvc.perform(get("/api/mascotas/5").accept(HAL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.citas").doesNotExist())
                .andExpect(jsonPath("$.propietario.password").doesNotExist());
    }

    // ---------- Expediente ----------

    @Test
    @DisplayName("obtenerRegistroMedico_enlazaAMascotaYVeterinario")
    void obtenerRegistroMedico_enlazaAMascotaYVeterinario() throws Exception {
        ExpedienteMedico registro = ExpedienteMedico.builder().id(4L).descripcion("Control").diagnostico("Sano")
                .tratamiento("Reposo").mascota(mascota).veterinario(veterinario).build();
        when(expedienteMedicoService.obtenerRegistroPorId(4L)).thenReturn(Optional.of(registro));

        mvc.perform(get("/api/expedientes/4").accept(HAL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href", endsWith("/api/expedientes/4")))
                .andExpect(jsonPath("$._links.expedientes.href", endsWith("/api/expedientes")))
                .andExpect(jsonPath("$._links.mascota.href", endsWith("/api/mascotas/5")))
                .andExpect(jsonPath("$._links.veterinario.href", endsWith("/api/usuarios/2")));
    }

    @Test
    @DisplayName("listarExpedientes_devuelveColeccionConSelf")
    void listarExpedientes_devuelveColeccionConSelf() throws Exception {
        ExpedienteMedico registro = ExpedienteMedico.builder().id(4L).descripcion("Control").diagnostico("Sano")
                .tratamiento("Reposo").mascota(mascota).veterinario(veterinario).build();
        when(expedienteMedicoService.listarTodosLosRegistros()).thenReturn(List.of(registro));

        mvc.perform(get("/api/expedientes").accept(HAL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href", endsWith("/api/expedientes")))
                .andExpect(content().string(containsString("/api/expedientes/4")));
    }

    // ---------- Producto y Venta ----------

    @Test
    @DisplayName("obtenerProducto_enlazaAlCatalogoYASuCategoria")
    void obtenerProducto_enlazaAlCatalogoYASuCategoria() throws Exception {
        Producto p = Producto.builder().id(1L).nombre("Collar").precio(new BigDecimal("5990")).stock(3).categoria("Accesorios").build();
        when(productoService.obtenerProductoPorId(1L)).thenReturn(Optional.of(p));

        mvc.perform(get("/api/productos/1").accept(HAL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href", endsWith("/api/productos/1")))
                .andExpect(jsonPath("$._links.productos.href", endsWith("/api/productos")))
                .andExpect(jsonPath("$._links['misma-categoria'].href", containsString("categoria=Accesorios")));
    }

    @Test
    @DisplayName("obtenerVenta_enlazaAUsuarioYACadaProducto")
    void obtenerVenta_enlazaAUsuarioYACadaProducto() throws Exception {
        Producto p = Producto.builder().id(1L).nombre("Collar").precio(new BigDecimal("5990")).stock(3).build();
        Venta venta = Venta.builder().id(8L).usuario(cliente).productos(List.of(p)).total(new BigDecimal("5990")).build();
        when(ventaService.obtenerVentaPorId(8L)).thenReturn(Optional.of(venta));

        mvc.perform(get("/api/ventas/8").accept(HAL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href", endsWith("/api/ventas/8")))
                .andExpect(jsonPath("$._links.usuario.href", endsWith("/api/usuarios/3")))
                .andExpect(jsonPath("$._links.producto.href", endsWith("/api/productos/1")))
                .andExpect(jsonPath("$._links.ventas.href", endsWith("/api/ventas")));
    }
}
