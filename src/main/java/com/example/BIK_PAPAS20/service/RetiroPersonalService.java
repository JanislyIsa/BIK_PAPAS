package com.example.BIK_PAPAS20.service;

import com.example.BIK_PAPAS20.dto.EmpleadoResumen;
import com.example.BIK_PAPAS20.modelo.RetiroPersonal;

import java.time.LocalDate;
import java.util.List;

public interface RetiroPersonalService {

    List<EmpleadoResumen> listarEmpleadosActivos();

    List<RetiroPersonal> listarHistorial();

    RetiroPersonal registrar(Long idEmpleado, LocalDate fechaRetiro, String tipoRetiro, String motivo);
}
