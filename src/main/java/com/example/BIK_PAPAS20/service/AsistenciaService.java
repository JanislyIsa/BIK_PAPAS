package com.example.BIK_PAPAS20.service;

import com.example.BIK_PAPAS20.dto.AsistenciaFila;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface AsistenciaService {

    List<AsistenciaFila> listarParaFecha(LocalDate fecha);

    void registrar(Long idEmpleado, LocalDate fecha, String horaIngreso, String horaSalida);

    Map<String, Long> resumenDia(LocalDate fecha);
}
