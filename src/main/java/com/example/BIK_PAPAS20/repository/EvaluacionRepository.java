package com.example.BIK_PAPAS20.repository;

import com.example.BIK_PAPAS20.modelo.Evaluacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EvaluacionRepository extends JpaRepository<Evaluacion, Long> {

    Optional<Evaluacion> findTopByPostulante_IdPostulanteOrderByFechaEvaluacionDesc(Long idPostulante);

    List<Evaluacion> findByPostulante_IdPostulanteOrderByFechaEvaluacionDesc(Long idPostulante);
}
