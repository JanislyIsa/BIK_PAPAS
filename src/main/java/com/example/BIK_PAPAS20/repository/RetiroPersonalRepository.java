package com.example.BIK_PAPAS20.repository;

import com.example.BIK_PAPAS20.modelo.RetiroPersonal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface RetiroPersonalRepository extends JpaRepository<RetiroPersonal, Long> {

    @Query("SELECT r FROM RetiroPersonal r " +
           "JOIN FETCH r.empleado e JOIN FETCH e.postulante p JOIN FETCH p.persona " +
           "JOIN FETCH r.tipoRetiro " +
           "ORDER BY r.fechaRetiro DESC, r.idRetiro DESC")
    List<RetiroPersonal> findTodosConDetalle();
}
