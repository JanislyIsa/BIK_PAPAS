package com.example.BIK_PAPAS20.repository;

import com.example.BIK_PAPAS20.modelo.EstadoEmpleado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EstadoEmpleadoRepository extends JpaRepository<EstadoEmpleado, Long> {

    Optional<EstadoEmpleado> findByNombreIgnoreCase(String nombre);
}
