package com.example.BIK_PAPAS20.repository;

import com.example.BIK_PAPAS20.modelo.BoletaPago;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface BoletaPagoRepository extends JpaRepository<BoletaPago, Long> {

    @Query("SELECT b FROM BoletaPago b " +
           "JOIN FETCH b.empleado e JOIN FETCH e.postulante p JOIN FETCH p.persona " +
           "ORDER BY b.fechaEmision DESC, b.idBoleta DESC")
    List<BoletaPago> findTodasConDetalle();
}
