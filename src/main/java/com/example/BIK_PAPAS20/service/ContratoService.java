package com.example.BIK_PAPAS20.service;

import com.example.BIK_PAPAS20.modelo.Contrato;
import com.example.BIK_PAPAS20.modelo.Postulante;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface ContratoService {

    List<Postulante> listarPostulantesDisponibles();

    List<Contrato> listarTodos();

    Contrato contratar(Long idPostulante, String nombreCargo, BigDecimal sueldo,
                        LocalDate fechaInicio, LocalDate fechaFin);
}
