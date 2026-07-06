package com.example.BIK_PAPAS20.repository;

import com.example.BIK_PAPAS20.modelo.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    @Query("SELECT p FROM Producto p WHERE p.disponible = true")
    List<Producto> findByDisponibleTrue();

    @Query("SELECT p FROM Producto p WHERE p.disponible = true AND p.stockDisponible <= :umbral ORDER BY p.stockDisponible ASC")
    List<Producto> findStockBajo(@Param("umbral") int umbral);

    @Query("SELECT COUNT(p) FROM Producto p WHERE p.disponible = true AND p.stockDisponible <= :umbral")
    long countStockBajo(@Param("umbral") int umbral);
}
