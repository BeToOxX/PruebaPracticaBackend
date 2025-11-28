package com.pruebapback.pruebapBack.services;

import com.pruebapback.pruebapBack.DTO.MaestroDTO;
import com.pruebapback.pruebapBack.models.Maestro;
import com.pruebapback.pruebapBack.models.Detalle;
import com.pruebapback.pruebapBack.repository.MaestroRepository;
import com.pruebapback.pruebapBack.repository.DetalleRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class MaestroService {

    private final MaestroRepository maestroRepository;
    private final DetalleRepository detalleRepository;

    //Crear un nuevo Maestro

    public MaestroDTO crearMaestro(MaestroDTO maestroDTO) {
        // Validar que el NIT no exista
        if (maestroRepository.existsByNit(maestroDTO.getNit())) {
            throw new IllegalArgumentException("El NIT ya existe en la base de datos");
        }

         // Validar módulo 11 del NIT
        if (!validarModulo11(maestroDTO.getNit())) {
            throw new IllegalArgumentException("El NIT no es válido según el algoritmo de módulo 11");
        }

        // Convertir DTO a Entity
        Maestro maestro = dtoToEntity(maestroDTO);

        // Guardar maestro
        Maestro maestroGuardado = maestroRepository.save(maestro);

        // Guardar detalles
        if (maestroDTO.getDetalles() != null && !maestroDTO.getDetalles().isEmpty()) {
            List<Detalle> detalles = maestroDTO.getDetalles().stream()
                    .map(detalleDTO -> {
                        Detalle detalle = new Detalle();
                        detalle.setType(detalleDTO.getType());
                        detalle.setOrganization(detalleDTO.getOrganization());
                        detalle.setAcquiredCredential(detalleDTO.getAcquiredCredential());
                        detalle.setYear(detalleDTO.getYear());
                        detalle.setMaestro(maestroGuardado);
                        return detalle;
                    })
                    .collect(Collectors.toList());

            detalleRepository.saveAll(detalles);
            maestroGuardado.setDetalles(detalles);
        }

        return entityToDTO(maestroGuardado);
    }

    //Obtener un Maestro por ID
    public MaestroDTO obtenerMaestroById(Long id) {
        Maestro maestro = maestroRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Maestro no encontrado con ID: " + id));
        return entityToDTO(maestro);
    }

    //Obtener todos los Maestros con paginación y filtro por nombre
    public Page<MaestroDTO> obtenerMaestros(String nombre, Pageable pageable) {
        Page<Maestro> maestros;

        if (nombre != null && !nombre.isEmpty()) {
            maestros = maestroRepository.findByNameContainingIgnoreCase(nombre, pageable);
        } else {
            maestros = maestroRepository.findAll(pageable);
        }

        return maestros.map(this::entityToDTO);
    }

    //Actualizar un Maestro
    public MaestroDTO actualizarMaestro(Long id, MaestroDTO maestroDTO) {
        try {
            System.out.println(" ACTUALIZANDO MAESTRO ID: " + id );

            Maestro maestro = maestroRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Maestro no encontrado con ID: " + id));

            maestro.setName(maestroDTO.getName());
            maestro.setAddress(maestroDTO.getAddress());
            maestro.setPhoneNumber(maestroDTO.getPhoneNumber());

            // Actualizar detalles
            if (maestroDTO.getDetalles() != null) {
                System.out.println("Eliminando detalles antiguos: " + maestro.getDetalles().size());
                detalleRepository.deleteAll(maestro.getDetalles());
                maestro.getDetalles().clear();

                System.out.println("Agregando nuevos detalles: " + maestroDTO.getDetalles().size());
                List<Detalle> nuevosDetalles = maestroDTO.getDetalles().stream()
                        .map(detalleDTO -> {
                            Detalle detalle = new Detalle();
                            detalle.setType(detalleDTO.getType());
                            detalle.setOrganization(detalleDTO.getOrganization());
                            detalle.setAcquiredCredential(detalleDTO.getAcquiredCredential());
                            detalle.setYear(detalleDTO.getYear());
                            detalle.setMaestro(maestro);
                            return detalle;
                        })
                        .collect(Collectors.toList());

                maestro.setDetalles(nuevosDetalles);
            }

            Maestro maestroActualizado = maestroRepository.save(maestro);
            System.out.println("MAESTRO ACTUALIZADO EXITOSAMENTE");

            return entityToDTO(maestroActualizado);

        } catch (Exception e) {
            System.out.println("ERROR en actualizar Maestro: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    //Eliminar un Maestro
    public void eliminarMaestro(Long id) {
        if (!maestroRepository.existsById(id)) {
            throw new IllegalArgumentException("Maestro no encontrado con ID: " + id);
        }
        maestroRepository.deleteById(id);
    }

    //Validar NIT usando módulo 11
    private boolean validarModulo11(String nit) {
        if (nit == null || nit.length() != 10) {
            return false;
        }

        try {
            int[] pesos = {7, 6, 5, 4, 3, 2, 7, 6, 5, 4};
            int suma = 0;

            for (int i = 0; i < 9; i++) {
                suma += Integer.parseInt(String.valueOf(nit.charAt(i))) * pesos[i];
            }

            int resto = suma % 11;
            int digito = 11 - resto;
            if (digito == 11) digito = 0;
            if (digito == 10) digito = 9;

            return digito == Integer.parseInt(String.valueOf(nit.charAt(9)));
        } catch (Exception e) {
            return false;
        }
    }

    //Convertir Entity a DTO
    private MaestroDTO entityToDTO(Maestro maestro) {
        if (maestro == null) return null;

        List<com.pruebapback.pruebapBack.DTO.DetalleDTO> detallesDTO = maestro.getDetalles() != null
                ? maestro.getDetalles().stream()
                .map(detalle -> com.pruebapback.pruebapBack.DTO.DetalleDTO.builder()
                        .id(detalle.getId())
                        .type(detalle.getType())
                        .organization(detalle.getOrganization())
                        .acquiredCredential(detalle.getAcquiredCredential())
                        .year(detalle.getYear())
                        .build())
                .collect(Collectors.toList())
                : null;

        return MaestroDTO.builder()
                .id(maestro.getId())
                .nit(maestro.getNit())
                .name(maestro.getName())
                .address(maestro.getAddress())
                .phoneNumber(maestro.getPhoneNumber())
                .detalles(detallesDTO)
                .build();
    }

    //Convertir DTO a Entity
    private Maestro dtoToEntity(MaestroDTO maestroDTO) {
        if (maestroDTO == null) return null;

        return Maestro.builder()
                .nit(maestroDTO.getNit())
                .name(maestroDTO.getName())
                .address(maestroDTO.getAddress())
                .phoneNumber(maestroDTO.getPhoneNumber())
                .build();
    }
}