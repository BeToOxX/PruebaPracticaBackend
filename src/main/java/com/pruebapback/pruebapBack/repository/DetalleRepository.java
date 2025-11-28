package com.pruebapback.pruebapBack.repository;


import com.pruebapback.pruebapBack.models.Detalle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DetalleRepository extends JpaRepository<Detalle, Long> {

    // Buscar todos los detalles de un maestro
    List<Detalle> findByMaestroId(Long maestroId);
}
