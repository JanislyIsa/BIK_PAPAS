package com.example.BIK_PAPAS20.repository;

import com.example.BIK_PAPAS20.modelo.TipoRetiro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TipoRetiroRepository extends JpaRepository<TipoRetiro, Long> {

    Optional<TipoRetiro> findByNombreTipoIgnoreCase(String nombreTipo);
}
