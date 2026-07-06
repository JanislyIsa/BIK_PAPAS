package com.example.BIK_PAPAS20.repository;

import com.example.BIK_PAPAS20.modelo.Asistencia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AsistenciaRepository extends JpaRepository<Asistencia, Long> {

    Optional<Asistencia> findByEmpleado_IdEmpleadoAndFecha(Long idEmpleado, LocalDate fecha);

    List<Asistencia> findByFecha(LocalDate fecha);

    long countByEmpleado_IdEmpleadoAndFechaBetween(Long idEmpleado, LocalDate desde, LocalDate hasta);
}
