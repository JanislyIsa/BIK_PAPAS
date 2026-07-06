package com.example.BIK_PAPAS20.repository;

import com.example.BIK_PAPAS20.modelo.Venta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface VentaRepository extends JpaRepository<Venta, Long> {
    List<Venta> findBySesionCaja_IdSesion(Long idSesion);

    @Query("SELECT COALESCE(SUM(v.total), 0) FROM Venta v WHERE v.sesionCaja.idSesion = :idSesion")
    BigDecimal sumTotalBySesionCaja_IdSesion(@Param("idSesion") Long idSesion);

    @Query("SELECT COALESCE(SUM(v.total), 0) FROM Venta v WHERE CAST(v.fechaVenta AS LocalDate) = :fecha")
    BigDecimal sumTotalByFecha(@Param("fecha") LocalDate fecha);

    @Query("SELECT CAST(v.fechaVenta AS LocalDate) AS dia, COALESCE(SUM(v.total), 0) AS total " +
            "FROM Venta v WHERE v.fechaVenta >= :desde GROUP BY CAST(v.fechaVenta AS LocalDate) ORDER BY dia")
    List<Object[]> ventasPorDia(@Param("desde") java.time.LocalDateTime desde);
}