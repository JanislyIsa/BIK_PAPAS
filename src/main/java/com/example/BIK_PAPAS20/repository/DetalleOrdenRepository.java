package com.example.BIK_PAPAS20.repository;

import com.example.BIK_PAPAS20.modelo.DetalleOrden;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DetalleOrdenRepository extends JpaRepository<DetalleOrden, Long> {
    List<DetalleOrden> findByOrden_IdOrden(Long idOrden);
}
