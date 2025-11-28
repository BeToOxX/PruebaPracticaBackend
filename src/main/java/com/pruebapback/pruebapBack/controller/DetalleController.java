package com.pruebapback.pruebapBack.controller;


import com.pruebapback.pruebapBack.DTO.DetalleDTO;
import com.pruebapback.pruebapBack.services.DetalleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/detalles")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class DetalleController {

    private final DetalleService detalleService;

    //Obtener todos los detalles de un Maestro
    @GetMapping("/maestro/{maestroId}")
    public ResponseEntity<List<DetalleDTO>> obtenerDetallesPorMaestro(@PathVariable Long maestroId) {
        try {
            List<DetalleDTO> detalles = detalleService.obtenerDetallesPorMaestro(maestroId);
            return ResponseEntity.ok(detalles);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    //Obtener un Detalle por ID
    @GetMapping("/{id}")
    public ResponseEntity<DetalleDTO> obtenerDetalleById(@PathVariable Long id) {
        try {
            DetalleDTO detalle = detalleService.obtenerDetalleById(id);
            return ResponseEntity.ok(detalle);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    //Crear un nuevo Detalle
    @PostMapping
    public ResponseEntity<DetalleDTO> crearDetalle(
            @RequestParam Long maestroId,
            @Valid @RequestBody DetalleDTO detalleDTO) {
        try {
            DetalleDTO detalleCreado = detalleService.crearDetalle(maestroId, detalleDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(detalleCreado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    //Actualizar un Detalle
    @PutMapping("/{id}")
    public ResponseEntity<DetalleDTO> actualizarDetalle(
            @PathVariable Long id,
            @Valid @RequestBody DetalleDTO detalleDTO) {
        try {
            DetalleDTO detalleActualizado = detalleService.actualizarDetalle(id, detalleDTO);
            return ResponseEntity.ok(detalleActualizado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    //Eliminar un Detalle
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarDetalle(@PathVariable Long id) {
        try {
            detalleService.eliminarDetalle(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
