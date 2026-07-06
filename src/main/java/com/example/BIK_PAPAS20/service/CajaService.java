package com.example.BIK_PAPAS20.service;

import com.example.BIK_PAPAS20.modelo.SesionCaja;
import com.example.BIK_PAPAS20.modelo.Usuario;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface CajaService {

    Optional<SesionCaja> obtenerSesionAbiertaDeUsuario(Long idUsuario);

    List<SesionCaja> listarPendientesDeValidacion();

    Optional<SesionCaja> obtenerPendienteDeValidacion(Long idSesion);

    List<SesionCaja> listarHistorialCierres(int limite);

    BigDecimal calcularTotalSistema(Long idSesion);

    SesionCaja abrirCaja(Usuario usuario, BigDecimal billetes, BigDecimal monedas);

    SesionCaja declararCierre(Long idSesion, BigDecimal billetes, BigDecimal monedas,
                              BigDecimal totalYape, BigDecimal totalPlin, String observacion);

    SesionCaja validarCierre(Long idSesion, BigDecimal montoFondoVuelto, String motivo);
}