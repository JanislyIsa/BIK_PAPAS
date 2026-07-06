package com.example.BIK_PAPAS20.repository;

import com.example.BIK_PAPAS20.modelo.Orden;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface OrdenRepository extends JpaRepository<Orden, Long> {
    List<Orden> findByEstado(String estado);
    List<Orden> findByCliente_IdCliente(Long idCliente);

    @Query("SELECT o FROM Orden o JOIN FETCH o.cliente ORDER BY o.fechaHora DESC")
    List<Orden> findAllConCliente();

    @Query("SELECT o FROM Orden o JOIN FETCH o.cliente ORDER BY o.fechaHora DESC")
    org.springframework.data.domain.Page<Orden> findUltimasOrdenes(org.springframework.data.domain.Pageable pageable);

    @Query("SELECT COUNT(o) FROM Orden o WHERE o.estado NOT IN ('entregado')")
    long countOrdenesActivas();
}
