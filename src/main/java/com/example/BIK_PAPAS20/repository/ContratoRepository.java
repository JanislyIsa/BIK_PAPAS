package com.example.BIK_PAPAS20.repository;

import com.example.BIK_PAPAS20.modelo.Contrato;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ContratoRepository extends JpaRepository<Contrato, Long> {

    @Query("SELECT c FROM Contrato c " +
           "JOIN FETCH c.empleado e JOIN FETCH e.postulante p JOIN FETCH p.persona " +
           "JOIN FETCH c.cargo JOIN FETCH c.estadoContrato " +
           "ORDER BY c.idContrato DESC")
    List<Contrato> findTodosConDetalle();

    Optional<Contrato> findTopByEmpleado_IdEmpleadoAndEstadoContrato_NombreIgnoreCaseOrderByFechaInicioDesc(
            Long idEmpleado, String estadoContrato);
}
