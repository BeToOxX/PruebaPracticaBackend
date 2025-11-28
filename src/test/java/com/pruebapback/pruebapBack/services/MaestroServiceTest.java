package com.pruebapback.pruebapBack.services;

import com.pruebapback.pruebapBack.DTO.MaestroDTO;
import com.pruebapback.pruebapBack.models.Maestro;
import com.pruebapback.pruebapBack.repository.MaestroRepository;
import com.pruebapback.pruebapBack.repository.DetalleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class MaestroServiceTest {

    @Mock
    private MaestroRepository maestroRepository;

    @Mock
    private DetalleRepository detalleRepository;

    @InjectMocks
    private MaestroService maestroService;

    private MaestroDTO maestroDTO;
    private Maestro maestro;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        maestroDTO = MaestroDTO.builder()
                .nit("1234567891")
                .name("Carlos López")
                .address("Calle 1 #123")
                .phoneNumber("55123456")
                .detalles(new ArrayList<>())
                .build();

        maestro = Maestro.builder()
                .id(1L)
                .nit("1234567891")
                .name("Carlos López")
                .address("Calle 1 #123")
                .phoneNumber("55123456")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .detalles(new ArrayList<>())
                .build();
    }

    @Test
    void testCrearMaestroExitosamente() {
        when(maestroRepository.existsByNit(maestroDTO.getNit())).thenReturn(false);
        when(maestroRepository.save(any(Maestro.class))).thenReturn(maestro);

        MaestroDTO resultado = maestroService.crearMaestro(maestroDTO);

        assertNotNull(resultado);
        assertEquals("1234567891", resultado.getNit());
        assertEquals("Carlos López", resultado.getName());
        verify(maestroRepository, times(1)).save(any(Maestro.class));
    }

    @Test
    void testCrearMaestroConNITDuplicado() {
        when(maestroRepository.existsByNit(maestroDTO.getNit())).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> {
            maestroService.crearMaestro(maestroDTO);
        });

        verify(maestroRepository, never()).save(any(Maestro.class));
    }

    @Test
    void testObtenerMaestroById() {
        when(maestroRepository.findById(1L)).thenReturn(Optional.of(maestro));

        MaestroDTO resultado = maestroService.obtenerMaestroById(1L);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("Carlos López", resultado.getName());
        verify(maestroRepository, times(1)).findById(1L);
    }

    @Test
    void testObtenerMaestroByIdNoEncontrado() {
        when(maestroRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> {
            maestroService.obtenerMaestroById(999L);
        });
    }

    @Test
    void testObtenerMaestrosConPaginacion() {
        Pageable pageable = PageRequest.of(0, 5);
        List<Maestro> maestros = List.of(maestro);
        Page<Maestro> page = new PageImpl<>(maestros, pageable, 1);

        when(maestroRepository.findAll(pageable)).thenReturn(page);

        Page<MaestroDTO> resultado = maestroService.obtenerMaestros(null, pageable);

        assertNotNull(resultado);
        assertEquals(1, resultado.getTotalElements());
        verify(maestroRepository, times(1)).findAll(pageable);
    }

    @Test
    void testObtenerMaestrosConFiltro() {
        Pageable pageable = PageRequest.of(0, 5);
        List<Maestro> maestros = List.of(maestro);
        Page<Maestro> page = new PageImpl<>(maestros, pageable, 1);

        when(maestroRepository.findByNameContainingIgnoreCase("Carlos", pageable)).thenReturn(page);

        Page<MaestroDTO> resultado = maestroService.obtenerMaestros("Carlos", pageable);

        assertNotNull(resultado);
        assertEquals(1, resultado.getTotalElements());
        verify(maestroRepository, times(1)).findByNameContainingIgnoreCase("Carlos", pageable);
    }

    @Test
    void testActualizarMaestro() {
        when(maestroRepository.findById(1L)).thenReturn(Optional.of(maestro));
        when(maestroRepository.save(any(Maestro.class))).thenReturn(maestro);

        maestroDTO.setName("Carlos López García");
        MaestroDTO resultado = maestroService.actualizarMaestro(1L, maestroDTO);

        assertNotNull(resultado);
        assertEquals("Carlos López García", resultado.getName());
        verify(maestroRepository, times(1)).save(any(Maestro.class));
    }

    @Test
    void testEliminarMaestro() {
        when(maestroRepository.existsById(1L)).thenReturn(true);

        maestroService.eliminarMaestro(1L);

        verify(maestroRepository, times(1)).deleteById(1L);
    }

    @Test
    void testEliminarMaestroNoEncontrado() {
        when(maestroRepository.existsById(999L)).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> {
            maestroService.eliminarMaestro(999L);
        });

        verify(maestroRepository, never()).deleteById(999L);
    }
}