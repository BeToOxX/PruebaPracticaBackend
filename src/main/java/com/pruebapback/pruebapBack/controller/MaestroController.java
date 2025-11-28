package com.pruebapback.pruebapBack.controller;

import com.pruebapback.pruebapBack.DTO.MaestroDTO;
import com.pruebapback.pruebapBack.services.MaestroService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/maestros")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class MaestroController {

    private final MaestroService maestroService;

    //Crear un nuevo Maestro
    @PostMapping
    public ResponseEntity<MaestroDTO> crearMaestro(@Valid @RequestBody MaestroDTO maestroDTO) {
        try {
            MaestroDTO maestroCreado = maestroService.crearMaestro(maestroDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(maestroCreado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    //Obtener todos los Maestros con paginación y filtro
    @GetMapping
    public ResponseEntity<Page<MaestroDTO>> obtenerMaestros(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(required = false) String nombre,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection) {

        Sort.Direction direction = sortDirection.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

        Page<MaestroDTO> maestros = maestroService.obtenerMaestros(nombre, pageable);
        return ResponseEntity.ok(maestros);
    }

    //Obtener un Maestro por ID
    @GetMapping("/{id}")
    public ResponseEntity<MaestroDTO> obtenerMaestroById(@PathVariable Long id) {
        try {
            MaestroDTO maestro = maestroService.obtenerMaestroById(id);
            return ResponseEntity.ok(maestro);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    //Actualizar un Maestro
    @PutMapping("/update/{id}")
    public ResponseEntity<MaestroDTO> actualizarMaestro(
            @PathVariable Long id,
            @Valid @RequestBody MaestroDTO maestroDTO) {
        try {
            MaestroDTO maestroActualizado = maestroService.actualizarMaestro(id, maestroDTO);
            return ResponseEntity.ok(maestroActualizado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    //Eliminar un Maestro
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarMaestro(@PathVariable Long id) {
        try {
            maestroService.eliminarMaestro(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}