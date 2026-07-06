package com.example.BIK_PAPAS20.repository;

import com.example.BIK_PAPAS20.modelo.EstadoEvaluacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EstadoEvaluacionRepository extends JpaRepository<EstadoEvaluacion, Long> {

    Optional<EstadoEvaluacion> findByNombreIgnoreCase(String nombre);
}
