package com.example.BIK_PAPAS20.service;

import com.example.BIK_PAPAS20.dto.EmpleadoResumen;
import com.example.BIK_PAPAS20.modelo.BoletaPago;
import com.example.BIK_PAPAS20.modelo.Contrato;

import java.util.List;
import java.util.Optional;

public interface BoletaPagoService {

    List<EmpleadoResumen> listarEmpleadosActivos();

    List<BoletaPago> listarHistorial();

    Optional<Contrato> contratoVigente(Long idEmpleado);

    long diasTrabajadosMesActual(Long idEmpleado);

    BoletaPago generar(Long idEmpleado, Integer diasTrabajados);
}
