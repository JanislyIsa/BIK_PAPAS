package com.example.BIK_PAPAS20.repository;

import com.example.BIK_PAPAS20.modelo.EstadoContrato;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EstadoContratoRepository extends JpaRepository<EstadoContrato, Long> {

    Optional<EstadoContrato> findByNombreIgnoreCase(String nombre);
}
