package com.example.BIK_PAPAS20.serviceImpl;

import com.example.BIK_PAPAS20.dto.EmpleadoResumen;
import com.example.BIK_PAPAS20.modelo.BoletaPago;
import com.example.BIK_PAPAS20.modelo.Contrato;
import com.example.BIK_PAPAS20.modelo.Empleado;
import com.example.BIK_PAPAS20.modelo.Persona;
import com.example.BIK_PAPAS20.repository.AsistenciaRepository;
import com.example.BIK_PAPAS20.repository.BoletaPagoRepository;
import com.example.BIK_PAPAS20.repository.ContratoRepository;
import com.example.BIK_PAPAS20.repository.EmpleadoRepository;
import com.example.BIK_PAPAS20.service.BoletaPagoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class BoletaPagoServiceImpl implements BoletaPagoService {

    private static final BigDecimal TASA_DESCUENTO = new BigDecimal("0.13"); // AFP/ONP + otros, simplificado

    private final BoletaPagoRepository boletaPagoRepository;
    private final EmpleadoRepository empleadoRepository;
    private final ContratoRepository contratoRepository;
    private final AsistenciaRepository asistenciaRepository;

    public BoletaPagoServiceImpl(BoletaPagoRepository boletaPagoRepository,
                                  EmpleadoRepository empleadoRepository,
                                  ContratoRepository contratoRepository,
                                  AsistenciaRepository asistenciaRepository) {
        this.boletaPagoRepository = boletaPagoRepository;
        this.empleadoRepository = empleadoRepository;
        this.contratoRepository = contratoRepository;
        this.asistenciaRepository = asistenciaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmpleadoResumen> listarEmpleadosActivos() {
        List<Empleado> activos = empleadoRepository.findActivosOrdenados();
        return activos.stream().map(emp -> {
            Persona per = emp.getPostulante().getPersona();
            String nombreCompleto = per.getNombre() + " " + per.getApellido();
            String iniciales = "" +
                    (per.getNombre().isEmpty() ? '?' : Character.toUpperCase(per.getNombre().charAt(0))) +
                    (per.getApellido().isEmpty() ? '?' : Character.toUpperCase(per.getApellido().charAt(0)));
            return new EmpleadoResumen(emp.getIdEmpleado(), nombreCompleto, per.getDni(), iniciales);
        }).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BoletaPago> listarHistorial() {
        return boletaPagoRepository.findTodasConDetalle();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Contrato> contratoVigente(Long idEmpleado) {
        return contratoRepository.findTopByEmpleado_IdEmpleadoAndEstadoContrato_NombreIgnoreCaseOrderByFechaInicioDesc(
                idEmpleado, "vigente");
    }

    @Override
    @Transactional(readOnly = true)
    public long diasTrabajadosMesActual(Long idEmpleado) {
        LocalDate hoy = LocalDate.now();
        LocalDate inicioMes = hoy.withDayOfMonth(1);
        LocalDate finMes = hoy.withDayOfMonth(hoy.lengthOfMonth());
        return asistenciaRepository.countByEmpleado_IdEmpleadoAndFechaBetween(idEmpleado, inicioMes, finMes);
    }

    @Override
    @Transactional
    public BoletaPago generar(Long idEmpleado, Integer diasTrabajados) {
        Empleado empleado = empleadoRepository.findById(idEmpleado)
                .orElseThrow(() -> new IllegalArgumentException("Empleado no encontrado: " + idEmpleado));

        Contrato contrato = contratoVigente(idEmpleado)
                .orElseThrow(() -> new IllegalStateException("El empleado no tiene un contrato vigente"));

        int dias = (diasTrabajados == null || diasTrabajados < 0) ? 0 : Math.min(diasTrabajados, 30);
        BigDecimal sueldoBase = contrato.getSueldo();
        BigDecimal proporcion = BigDecimal.valueOf(dias).divide(BigDecimal.valueOf(30), 6, RoundingMode.HALF_UP);
        BigDecimal bruto = sueldoBase.multiply(proporcion).setScale(2, RoundingMode.HALF_UP);
        BigDecimal descuentos = bruto.multiply(TASA_DESCUENTO).setScale(2, RoundingMode.HALF_UP);
        BigDecimal neto = bruto.subtract(descuentos).setScale(2, RoundingMode.HALF_UP);
        if (neto.compareTo(BigDecimal.ZERO) < 0) neto = BigDecimal.ZERO;

        BoletaPago boleta = new BoletaPago();
        boleta.setEmpleado(empleado);
        boleta.setFechaEmision(LocalDate.now());
        boleta.setDiasTrabajados(dias);
        boleta.setSueldoBase(bruto);
        boleta.setDescuentos(descuentos);
        boleta.setSueldoNeto(neto);
        return boletaPagoRepository.save(boleta);
    }
}
