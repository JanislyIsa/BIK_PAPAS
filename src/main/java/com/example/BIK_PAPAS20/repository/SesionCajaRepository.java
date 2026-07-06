package com.example.BIK_PAPAS20.repository;

import com.example.BIK_PAPAS20.modelo.SesionCaja;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SesionCajaRepository extends JpaRepository<SesionCaja, Long> {

    @Query("SELECT sc FROM SesionCaja sc JOIN FETCH sc.usuario u JOIN FETCH u.rol WHERE sc.estadoSesion = 'ABIERTA' ORDER BY sc.fechaApertura DESC")
    List<SesionCaja> findSesionesAbiertas();

    @Query("SELECT COALESCE(SUM(sc.totalVentasSistema), 0) FROM SesionCaja sc WHERE sc.estadoSesion = 'ABIERTA'")
    java.math.BigDecimal sumSaldoSesionesAbiertas();

    @Query("SELECT sc FROM SesionCaja sc JOIN FETCH sc.usuario u JOIN FETCH u.rol ORDER BY sc.fechaApertura DESC")
    List<SesionCaja> findAllConUsuario();

    @Query("SELECT sc FROM SesionCaja sc JOIN FETCH sc.usuario u JOIN FETCH u.rol " +
            "WHERE u.idUsuario = :idUsuario AND sc.estadoSesion = 'ABIERTA' ORDER BY sc.fechaApertura DESC")
    List<SesionCaja> findAbiertasDeUsuario(@Param("idUsuario") Long idUsuario);

    @Query("SELECT sc FROM SesionCaja sc JOIN FETCH sc.usuario u JOIN FETCH u.rol " +
            "WHERE sc.estadoSesion = 'ABIERTA' AND sc.montoEfectivoCierre IS NOT NULL " +
            "ORDER BY sc.fechaCierre DESC")
    List<SesionCaja> findPendientesDeValidacion();
}