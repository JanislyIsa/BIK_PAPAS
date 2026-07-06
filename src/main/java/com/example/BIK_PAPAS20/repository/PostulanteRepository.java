package com.example.BIK_PAPAS20.repository;

import com.example.BIK_PAPAS20.modelo.Postulante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PostulanteRepository extends JpaRepository<Postulante, Long> {

    @Query("SELECT p FROM Postulante p JOIN FETCH p.persona ORDER BY p.idPostulante DESC")
    List<Postulante> findTodosConPersona();

    @Query("SELECT p FROM Postulante p JOIN FETCH p.persona " +
           "WHERE p.idPostulante NOT IN (SELECT e.postulante.idPostulante FROM Empleado e) " +
           "ORDER BY p.idPostulante DESC")
    List<Postulante> findSinContratar();
}
