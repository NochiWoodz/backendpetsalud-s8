package com.petsalud.backendpetsalud.hateoas;

import com.petsalud.backendpetsalud.controller.CitaController;
import com.petsalud.backendpetsalud.controller.ExpedienteMedicoController;
import com.petsalud.backendpetsalud.controller.MascotaController;
import com.petsalud.backendpetsalud.controller.NotificacionController;
import com.petsalud.backendpetsalud.controller.ProductoController;
import com.petsalud.backendpetsalud.controller.RecompensaController;
import com.petsalud.backendpetsalud.controller.UsuarioController;
import com.petsalud.backendpetsalud.controller.VentaController;
import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Notificacion;
import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.entity.Recompensa;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.entity.Venta;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;

import java.util.List;
import java.util.function.Function;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

/**
 * Construye los enlaces HATEOAS de cada recurso con {@code linkTo(methodOn(...))}: las URI se derivan de
 * los metodos de los controladores, por lo que si una ruta cambia el enlace se actualiza solo.
 * Los enlaces son dinamicos: dependen del estado del recurso (p. ej. una cita solo ofrece "cancelar"
 * y "completar" mientras esta Agendada) y de que existan sus relaciones (mascota, veterinario, ...).
 */
public final class Enlaces {

    private Enlaces() {
    }

    // ---------- Cita ----------

    public static EntityModel<Cita> de(Cita cita) {
        EntityModel<Cita> modelo = EntityModel.of(cita,
                linkTo(methodOn(CitaController.class).obtenerCitaPorId(cita.getId())).withSelfRel(),
                linkTo(methodOn(CitaController.class).listarTodasLasCitas()).withRel("citas"));
        if (cita.getMascota() != null && cita.getMascota().getId() != null) {
            Long mascotaId = cita.getMascota().getId();
            modelo.add(linkTo(methodOn(MascotaController.class).obtenerMascotaPorId(mascotaId)).withRel("mascota"));
            modelo.add(linkTo(methodOn(CitaController.class).listarCitasPorMascota(mascotaId)).withRel("citas-de-la-mascota"));
            modelo.add(linkTo(methodOn(ExpedienteMedicoController.class).listarRegistrosPorMascota(mascotaId)).withRel("expediente"));
        }
        if (cita.getVeterinario() != null && cita.getVeterinario().getId() != null) {
            Long vetId = cita.getVeterinario().getId();
            modelo.add(linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(vetId)).withRel("veterinario"));
            modelo.add(linkTo(methodOn(CitaController.class).listarCitasPorVeterinario(vetId)).withRel("agenda-del-veterinario"));
        }
        if (cita.estaAgendada()) {
            // Acciones disponibles solo mientras la cita esta Agendada
            modelo.add(linkTo(methodOn(CitaController.class).actualizarEstadoCita(cita.getId(), Cita.ESTADO_COMPLETADA)).withRel("completar"));
            modelo.add(linkTo(methodOn(CitaController.class).cancelarCita(cita.getId())).withRel("cancelar"));
        }
        return modelo;
    }

    public static CollectionModel<EntityModel<Cita>> citas(List<Cita> citas, Link self) {
        return coleccion(citas, (Cita e) -> de(e), self);
    }

    // ---------- Mascota ----------

    public static EntityModel<Mascota> de(Mascota mascota) {
        EntityModel<Mascota> modelo = EntityModel.of(mascota,
                linkTo(methodOn(MascotaController.class).obtenerMascotaPorId(mascota.getId())).withSelfRel(),
                linkTo(methodOn(CitaController.class).listarCitasPorMascota(mascota.getId())).withRel("citas"),
                linkTo(methodOn(ExpedienteMedicoController.class).listarRegistrosPorMascota(mascota.getId())).withRel("expediente"));
        if (mascota.getPropietario() != null && mascota.getPropietario().getId() != null) {
            Long propietarioId = mascota.getPropietario().getId();
            modelo.add(linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(propietarioId)).withRel("propietario"));
            modelo.add(linkTo(methodOn(MascotaController.class).listarMascotasPorPropietario(propietarioId)).withRel("mascotas-del-propietario"));
        }
        return modelo;
    }

    public static CollectionModel<EntityModel<Mascota>> mascotas(List<Mascota> mascotas, Link self) {
        return coleccion(mascotas, (Mascota e) -> de(e), self);
    }

    // ---------- Expediente medico ----------

    public static EntityModel<ExpedienteMedico> de(ExpedienteMedico registro) {
        EntityModel<ExpedienteMedico> modelo = EntityModel.of(registro,
                linkTo(methodOn(ExpedienteMedicoController.class).obtenerRegistroPorId(registro.getId())).withSelfRel(),
                linkTo(methodOn(ExpedienteMedicoController.class).listarTodosLosRegistros()).withRel("expedientes"));
        if (registro.getMascota() != null && registro.getMascota().getId() != null) {
            Long mascotaId = registro.getMascota().getId();
            modelo.add(linkTo(methodOn(MascotaController.class).obtenerMascotaPorId(mascotaId)).withRel("mascota"));
            modelo.add(linkTo(methodOn(ExpedienteMedicoController.class).listarRegistrosPorMascota(mascotaId)).withRel("expediente-de-la-mascota"));
        }
        if (registro.getVeterinario() != null && registro.getVeterinario().getId() != null) {
            modelo.add(linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(registro.getVeterinario().getId())).withRel("veterinario"));
        }
        return modelo;
    }

    public static CollectionModel<EntityModel<ExpedienteMedico>> registros(List<ExpedienteMedico> registros, Link self) {
        return coleccion(registros, (ExpedienteMedico e) -> de(e), self);
    }

    // ---------- Producto ----------

    public static EntityModel<Producto> de(Producto producto) {
        EntityModel<Producto> modelo = EntityModel.of(producto,
                linkTo(methodOn(ProductoController.class).obtenerProductoPorId(producto.getId())).withSelfRel(),
                linkTo(methodOn(ProductoController.class).listarProductos()).withRel("productos"));
        if (producto.getCategoria() != null) {
            modelo.add(linkTo(methodOn(ProductoController.class).listarProductosPorCategoria(producto.getCategoria())).withRel("misma-categoria"));
        }
        return modelo;
    }

    public static CollectionModel<EntityModel<Producto>> productos(List<Producto> productos, Link self) {
        return coleccion(productos, (Producto e) -> de(e), self);
    }

    // ---------- Venta ----------

    public static EntityModel<Venta> de(Venta venta) {
        EntityModel<Venta> modelo = EntityModel.of(venta,
                linkTo(methodOn(VentaController.class).obtenerVentaPorId(venta.getId())).withSelfRel(),
                linkTo(methodOn(VentaController.class).listarTodasLasVentas()).withRel("ventas"));
        if (venta.getUsuario() != null && venta.getUsuario().getId() != null) {
            Long usuarioId = venta.getUsuario().getId();
            modelo.add(linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(usuarioId)).withRel("usuario"));
            modelo.add(linkTo(methodOn(VentaController.class).listarVentasPorUsuario(usuarioId)).withRel("ventas-del-usuario"));
        }
        if (venta.getProductos() != null) {
            venta.getProductos().stream()
                    .filter(p -> p.getId() != null)
                    .forEach(p -> modelo.add(linkTo(methodOn(ProductoController.class).obtenerProductoPorId(p.getId())).withRel("producto")));
        }
        return modelo;
    }

    public static CollectionModel<EntityModel<Venta>> ventas(List<Venta> ventas, Link self) {
        return coleccion(ventas, (Venta e) -> de(e), self);
    }

    // ---------- Recompensa ----------

    public static EntityModel<Recompensa> de(Recompensa recompensa) {
        EntityModel<Recompensa> modelo = EntityModel.of(recompensa,
                linkTo(methodOn(RecompensaController.class).obtenerRecompensaPorId(recompensa.getId())).withSelfRel());
        if (recompensa.getUsuario() != null && recompensa.getUsuario().getId() != null) {
            Long usuarioId = recompensa.getUsuario().getId();
            modelo.add(linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(usuarioId)).withRel("usuario"));
            modelo.add(linkTo(methodOn(RecompensaController.class).listarRecompensasPorUsuario(usuarioId)).withRel("recompensas-del-usuario"));
        }
        return modelo;
    }

    public static CollectionModel<EntityModel<Recompensa>> recompensas(List<Recompensa> recompensas, Link self) {
        return coleccion(recompensas, (Recompensa e) -> de(e), self);
    }

    // ---------- Notificacion ----------

    public static EntityModel<Notificacion> de(Notificacion notificacion) {
        EntityModel<Notificacion> modelo = EntityModel.of(notificacion,
                linkTo(methodOn(NotificacionController.class).obtenerNotificacionPorId(notificacion.getId())).withSelfRel());
        if (notificacion.getUsuario() != null && notificacion.getUsuario().getId() != null) {
            Long usuarioId = notificacion.getUsuario().getId();
            modelo.add(linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(usuarioId)).withRel("usuario"));
            modelo.add(linkTo(methodOn(NotificacionController.class).listarNotificacionesPorUsuario(usuarioId)).withRel("notificaciones-del-usuario"));
        }
        if (!Boolean.TRUE.equals(notificacion.getLeida())) {
            // Accion disponible solo mientras la notificacion no ha sido leida
            modelo.add(linkTo(methodOn(NotificacionController.class).marcarComoLeida(notificacion.getId())).withRel("marcar-leida"));
        }
        return modelo;
    }

    public static CollectionModel<EntityModel<Notificacion>> notificaciones(List<Notificacion> notificaciones, Link self) {
        return coleccion(notificaciones, (Notificacion e) -> de(e), self);
    }

    // ---------- Usuario ----------

    public static EntityModel<Usuario> de(Usuario usuario) {
        EntityModel<Usuario> modelo = EntityModel.of(usuario,
                linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(usuario.getId())).withSelfRel());
        if (usuario.getRol() == Rol.CLIENTE) {
            // Solo los clientes tienen mascotas
            modelo.add(linkTo(methodOn(MascotaController.class).listarMascotasPorPropietario(usuario.getId())).withRel("mascotas"));
        }
        if (usuario.getRol() == Rol.VETERINARIO) {
            modelo.add(linkTo(methodOn(CitaController.class).listarCitasPorVeterinario(usuario.getId())).withRel("agenda"));
        }
        modelo.add(linkTo(methodOn(VentaController.class).listarVentasPorUsuario(usuario.getId())).withRel("ventas"));
        modelo.add(linkTo(methodOn(RecompensaController.class).listarRecompensasPorUsuario(usuario.getId())).withRel("recompensas"));
        modelo.add(linkTo(methodOn(NotificacionController.class).listarNotificacionesPorUsuario(usuario.getId())).withRel("notificaciones"));
        return modelo;
    }

    public static CollectionModel<EntityModel<Usuario>> usuarios(List<Usuario> usuarios, Link self) {
        return coleccion(usuarios, (Usuario e) -> de(e), self);
    }

    // ---------- util ----------

    private static <T> CollectionModel<EntityModel<T>> coleccion(List<T> elementos, Function<T, EntityModel<T>> aModelo, Link self) {
        List<EntityModel<T>> modelos = elementos.stream().map(aModelo).toList();
        return CollectionModel.of(modelos, self);
    }
}
