package com.example.BIK_PAPAS20.repository;

import com.example.BIK_PAPAS20.modelo.EstadoCargo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EstadoCargoRepository extends JpaRepository<EstadoCargo, Long> {

    Optional<EstadoCargo> findByNombreIgnoreCase(String nombre);
}
