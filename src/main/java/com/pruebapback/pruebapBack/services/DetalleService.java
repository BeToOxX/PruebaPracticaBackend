package com.pruebapback.pruebapBack.services;


import com.pruebapback.pruebapBack.DTO.DetalleDTO;
import com.pruebapback.pruebapBack.models.Detalle;
import com.pruebapback.pruebapBack.models.Maestro;
import com.pruebapback.pruebapBack.repository.DetalleRepository;
import com.pruebapback.pruebapBack.repository.MaestroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class DetalleService {

    private final DetalleRepository detalleRepository;
    private final MaestroRepository maestroRepository;

    //Obtener todos los detalles de un Maestro
    public List<DetalleDTO> obtenerDetallesPorMaestro(Long maestroId) {
        Maestro maestro = maestroRepository.findById(maestroId)
                .orElseThrow(() -> new IllegalArgumentException("Maestro no encontrado con ID: " + maestroId));

        return detalleRepository.findByMaestroId(maestroId).stream()
                .map(this::entityToDTO)
                .collect(Collectors.toList());
    }

    //Obtener un Detalle por ID
    public DetalleDTO obtenerDetalleById(Long id) {
        Detalle detalle = detalleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Detalle no encontrado con ID: " + id));
        return entityToDTO(detalle);
    }

    //Crear un Detalle
    public DetalleDTO crearDetalle(Long maestroId, DetalleDTO detalleDTO) {
        Maestro maestro = maestroRepository.findById(maestroId)
                .orElseThrow(() -> new IllegalArgumentException("Maestro no encontrado con ID: " + maestroId));

        Detalle detalle = dtoToEntity(detalleDTO);
        detalle.setMaestro(maestro);

        Detalle detalleGuardado = detalleRepository.save(detalle);
        return entityToDTO(detalleGuardado);
    }

    //Actualizar un Detalle
    public DetalleDTO actualizarDetalle(Long id, DetalleDTO detalleDTO) {
        Detalle detalle = detalleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Detalle no encontrado con ID: " + id));

        detalle.setType(detalleDTO.getType());
        detalle.setOrganization(detalleDTO.getOrganization());
        detalle.setAcquiredCredential(detalleDTO.getAcquiredCredential());
        detalle.setYear(detalleDTO.getYear());

        Detalle detalleActualizado = detalleRepository.save(detalle);
        return entityToDTO(detalleActualizado);
    }

    //Eliminar un Detalle
    public void eliminarDetalle(Long id) {
        if (!detalleRepository.existsById(id)) {
            throw new IllegalArgumentException("Detalle no encontrado con ID: " + id);
        }
        detalleRepository.deleteById(id);
    }

    //Convertir Entity a DTO
    private DetalleDTO entityToDTO(Detalle detalle) {
        if (detalle == null) return null;

        return DetalleDTO.builder()
                .id(detalle.getId())
                .type(detalle.getType())
                .organization(detalle.getOrganization())
                .acquiredCredential(detalle.getAcquiredCredential())
                .year(detalle.getYear())
                .build();
    }

    //Convertir DTO a Entity
    private Detalle dtoToEntity(DetalleDTO detalleDTO) {
        if (detalleDTO == null) return null;

        return Detalle.builder()
                .type(detalleDTO.getType())
                .organization(detalleDTO.getOrganization())
                .acquiredCredential(detalleDTO.getAcquiredCredential())
                .year(detalleDTO.getYear())
                .build();
    }
}
