package com.pruebapback.pruebapBack.repository;


import com.pruebapback.pruebapBack.models.Maestro;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MaestroRepository extends JpaRepository<Maestro, Long> {

    // Buscar por NIT
    Optional<Maestro> findByNit(String nit);

    // Buscar y paginar por nombre
    Page<Maestro> findByNameContainingIgnoreCase(String name, Pageable pageable);

    // Verificar si existe un NIT
    boolean existsByNit(String nit);
}