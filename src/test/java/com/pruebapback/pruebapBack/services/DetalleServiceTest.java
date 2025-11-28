package com.pruebapback.pruebapBack.services;

import com.pruebapback.pruebapBack.DTO.DetalleDTO;
import com.pruebapback.pruebapBack.models.Detalle;
import com.pruebapback.pruebapBack.models.Maestro;
import com.pruebapback.pruebapBack.repository.DetalleRepository;
import com.pruebapback.pruebapBack.repository.MaestroRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class DetalleServiceTest {

    @Mock
    private DetalleRepository detalleRepository;

    @Mock
    private MaestroRepository maestroRepository;

    @InjectMocks
    private DetalleService detalleService;

    private DetalleDTO detalleDTO;
    private Detalle detalle;
    private Maestro maestro;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        maestro = Maestro.builder()
                .id(1L)
                .nit("3703823017")
                .name("Carlos López")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .detalles(new ArrayList<>())
                .build();

        detalleDTO = DetalleDTO.builder()
                .type("BACHELORS")
                .organization("Universidad XYZ")
                .acquiredCredential("Ingeniería en Sistemas")
                .year(2020)
                .build();

        detalle = Detalle.builder()
                .id(1L)
                .type("BACHELORS")
                .organization("Universidad XYZ")
                .acquiredCredential("Ingeniería en Sistemas")
                .year(2020)
                .maestro(maestro)
                .build();
    }

    @Test
    void testCrearDetalleExitosamente() {
        when(maestroRepository.findById(1L)).thenReturn(Optional.of(maestro));
        when(detalleRepository.save(any(Detalle.class))).thenReturn(detalle);

        DetalleDTO resultado = detalleService.crearDetalle(1L, detalleDTO);

        assertNotNull(resultado);
        assertEquals("BACHELORS", resultado.getType());
        assertEquals("Universidad XYZ", resultado.getOrganization());
        verify(detalleRepository, times(1)).save(any(Detalle.class));
    }

    @Test
    void testCrearDetalleConMaestroNoEncontrado() {
        when(maestroRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> {
            detalleService.crearDetalle(999L, detalleDTO);
        });

        verify(detalleRepository, never()).save(any(Detalle.class));
    }

    @Test
    void testObtenerDetalleById() {
        when(detalleRepository.findById(1L)).thenReturn(Optional.of(detalle));

        DetalleDTO resultado = detalleService.obtenerDetalleById(1L);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("BACHELORS", resultado.getType());
        verify(detalleRepository, times(1)).findById(1L);
    }

    @Test
    void testObtenerDetallesPorMaestro() {
        when(maestroRepository.findById(1L)).thenReturn(Optional.of(maestro));
        when(detalleRepository.findByMaestroId(1L)).thenReturn(List.of(detalle));

        List<DetalleDTO> resultado = detalleService.obtenerDetallesPorMaestro(1L);

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("BACHELORS", resultado.get(0).getType());
        verify(detalleRepository, times(1)).findByMaestroId(1L);
    }

    @Test
    void testActualizarDetalle() {
        when(detalleRepository.findById(1L)).thenReturn(Optional.of(detalle));
        when(detalleRepository.save(any(Detalle.class))).thenReturn(detalle);

        detalleDTO.setType("MASTERS");
        DetalleDTO resultado = detalleService.actualizarDetalle(1L, detalleDTO);

        assertNotNull(resultado);
        assertEquals("MASTERS", resultado.getType());
        verify(detalleRepository, times(1)).save(any(Detalle.class));
    }

    @Test
    void testEliminarDetalle() {
        when(detalleRepository.existsById(1L)).thenReturn(true);

        detalleService.eliminarDetalle(1L);

        verify(detalleRepository, times(1)).deleteById(1L);
    }

    @Test
    void testEliminarDetalleNoEncontrado() {
        when(detalleRepository.existsById(999L)).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> {
            detalleService.eliminarDetalle(999L);
        });

        verify(detalleRepository, never()).deleteById(999L);
    }
}
