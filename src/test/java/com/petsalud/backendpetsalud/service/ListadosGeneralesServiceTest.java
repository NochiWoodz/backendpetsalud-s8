package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import com.petsalud.backendpetsalud.repository.CitaRepository;
import com.petsalud.backendpetsalud.repository.ExpedienteMedicoRepository;
import com.petsalud.backendpetsalud.repository.MascotaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Listados generales (GET /api/citas y GET /api/expedientes) agregados en la Semana 8. */
@ExtendWith(MockitoExtension.class)
class ListadosGeneralesServiceTest {

    @Mock
    private CitaRepository citaRepository;
    @Mock
    private ExpedienteMedicoRepository expedienteRepository;
    @Mock
    private MascotaRepository mascotaRepository;
    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private CitaServiceImpl citaService;
    @InjectMocks
    private ExpedienteMedicoServiceImpl expedienteService;

    @Test
    @DisplayName("listarTodasLasCitas_devuelveLasDelRepositorio")
    void listarTodasLasCitas_devuelveLasDelRepositorio() {
        List<Cita> citas = List.of(Cita.builder().id(1L).build(), Cita.builder().id(2L).build());
        when(citaRepository.findAll()).thenReturn(citas);

        assertEquals(citas, citaService.listarTodasLasCitas());
        verify(citaRepository).findAll();
    }

    @Test
    @DisplayName("listarTodasLasCitas_sinDatos_devuelveListaVacia")
    void listarTodasLasCitas_sinDatos_devuelveListaVacia() {
        when(citaRepository.findAll()).thenReturn(List.of());

        assertTrue(citaService.listarTodasLasCitas().isEmpty());
    }

    @Test
    @DisplayName("listarTodosLosRegistros_devuelveLosDelRepositorio")
    void listarTodosLosRegistros_devuelveLosDelRepositorio() {
        List<ExpedienteMedico> registros = List.of(ExpedienteMedico.builder().id(1L).build());
        when(expedienteRepository.findAll()).thenReturn(registros);

        assertEquals(registros, expedienteService.listarTodosLosRegistros());
        verify(expedienteRepository).findAll();
    }
}
