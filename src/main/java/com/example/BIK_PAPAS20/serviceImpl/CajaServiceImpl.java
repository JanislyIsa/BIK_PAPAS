package com.example.BIK_PAPAS20.serviceImpl;

import com.example.BIK_PAPAS20.modelo.SesionCaja;
import com.example.BIK_PAPAS20.modelo.Usuario;
import com.example.BIK_PAPAS20.repository.SesionCajaRepository;
import com.example.BIK_PAPAS20.repository.VentaRepository;
import com.example.BIK_PAPAS20.service.CajaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class CajaServiceImpl implements CajaService {

    private static final String ESTADO_ABIERTA = "ABIERTA";
    private static final String ESTADO_CERRADA = "CERRADA";

    private final SesionCajaRepository sesionCajaRepository;
    private final VentaRepository ventaRepository;

    public CajaServiceImpl(SesionCajaRepository sesionCajaRepository, VentaRepository ventaRepository) {
        this.sesionCajaRepository = sesionCajaRepository;
        this.ventaRepository = ventaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SesionCaja> obtenerSesionAbiertaDeUsuario(Long idUsuario) {
        List<SesionCaja> abiertas = sesionCajaRepository.findAbiertasDeUsuario(idUsuario);
        return abiertas.isEmpty() ? Optional.empty() : Optional.of(abiertas.get(0));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SesionCaja> listarPendientesDeValidacion() {
        return sesionCajaRepository.findPendientesDeValidacion();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SesionCaja> obtenerPendienteDeValidacion(Long idSesion) {
        if (idSesion != null) {
            return sesionCajaRepository.findById(idSesion)
                    .filter(sc -> ESTADO_ABIERTA.equals(sc.getEstadoSesion()) && sc.getMontoEfectivoCierre() != null);
        }
        List<SesionCaja> pendientes = listarPendientesDeValidacion();
        return pendientes.isEmpty() ? Optional.empty() : Optional.of(pendientes.get(0));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SesionCaja> listarHistorialCierres(int limite) {
        return sesionCajaRepository.findAllConUsuario().stream()
                .filter(sc -> ESTADO_CERRADA.equals(sc.getEstadoSesion()))
                .limit(limite)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal calcularTotalSistema(Long idSesion) {
        return ventaRepository.sumTotalBySesionCaja_IdSesion(idSesion);
    }

    @Override
    @Transactional
    public SesionCaja abrirCaja(Usuario usuario, BigDecimal billetes, BigDecimal monedas) {
        if (usuario == null) {
            throw new IllegalArgumentException("Usuario inválido.");
        }
        if (obtenerSesionAbiertaDeUsuario(usuario.getIdUsuario()).isPresent()) {
            throw new IllegalStateException("Ya existe una sesión de caja abierta para este usuario.");
        }

        BigDecimal b = normalizar(billetes);
        BigDecimal m = normalizar(monedas);
        BigDecimal total = b.add(m);
        if (total.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El monto de apertura no puede ser negativo.");
        }

        SesionCaja sesion = new SesionCaja();
        sesion.setUsuario(usuario);
        sesion.setFechaApertura(LocalDate.now());
        sesion.setMontoApertura(total);
        sesion.setEstadoSesion(ESTADO_ABIERTA);
        return sesionCajaRepository.save(sesion);
    }

    @Override
    @Transactional
    public SesionCaja declararCierre(Long idSesion, BigDecimal billetes, BigDecimal monedas,
                                     BigDecimal totalYape, BigDecimal totalPlin, String observacion) {
        SesionCaja sesion = sesionCajaRepository.findById(idSesion)
                .orElseThrow(() -> new IllegalArgumentException("Sesión de caja no encontrada: " + idSesion));

        if (!ESTADO_ABIERTA.equals(sesion.getEstadoSesion())) {
            throw new IllegalStateException("Esta sesión ya fue validada y cerrada.");
        }

        BigDecimal efectivo = normalizar(billetes).add(normalizar(monedas));
        BigDecimal digital = normalizar(totalYape).add(normalizar(totalPlin));

        sesion.setFechaCierre(LocalDate.now());
        sesion.setMontoEfectivoCierre(efectivo);
        sesion.setMontoYapePlin(digital);
        sesion.setTotalVentasSistema(calcularTotalSistema(idSesion));
        sesion.setObservacion(observacion);
        return sesionCajaRepository.save(sesion);
    }

    @Override
    @Transactional
    public SesionCaja validarCierre(Long idSesion, BigDecimal montoFondoVuelto, String motivo) {
        SesionCaja sesion = sesionCajaRepository.findById(idSesion)
                .orElseThrow(() -> new IllegalArgumentException("Sesión de caja no encontrada: " + idSesion));

        if (sesion.getMontoEfectivoCierre() == null) {
            throw new IllegalStateException("El cajero aún no ha declarado el cierre de esta sesión.");
        }
        if (ESTADO_CERRADA.equals(sesion.getEstadoSesion())) {
            throw new IllegalStateException("Esta sesión ya fue validada anteriormente.");
        }

        sesion.setMontoFondoVuelto(normalizar(montoFondoVuelto));
        sesion.setMotivo(motivo);
        sesion.setEstadoSesion(ESTADO_CERRADA);
        return sesionCajaRepository.save(sesion);
    }

    private BigDecimal normalizar(BigDecimal valor) {
        return valor != null ? valor : BigDecimal.ZERO;
    }
}