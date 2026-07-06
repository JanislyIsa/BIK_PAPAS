package com.example.BIK_PAPAS20.serviceImpl;

import com.example.BIK_PAPAS20.dto.EmpleadoResumen;
import com.example.BIK_PAPAS20.modelo.Empleado;
import com.example.BIK_PAPAS20.modelo.EstadoEmpleado;
import com.example.BIK_PAPAS20.modelo.Persona;
import com.example.BIK_PAPAS20.modelo.RetiroPersonal;
import com.example.BIK_PAPAS20.modelo.TipoRetiro;
import com.example.BIK_PAPAS20.repository.EmpleadoRepository;
import com.example.BIK_PAPAS20.repository.EstadoEmpleadoRepository;
import com.example.BIK_PAPAS20.repository.RetiroPersonalRepository;
import com.example.BIK_PAPAS20.repository.TipoRetiroRepository;
import com.example.BIK_PAPAS20.service.RetiroPersonalService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class RetiroPersonalServiceImpl implements RetiroPersonalService {

    private final RetiroPersonalRepository retiroPersonalRepository;
    private final EmpleadoRepository empleadoRepository;
    private final TipoRetiroRepository tipoRetiroRepository;
    private final EstadoEmpleadoRepository estadoEmpleadoRepository;

    public RetiroPersonalServiceImpl(RetiroPersonalRepository retiroPersonalRepository,
                                      EmpleadoRepository empleadoRepository,
                                      TipoRetiroRepository tipoRetiroRepository,
                                      EstadoEmpleadoRepository estadoEmpleadoRepository) {
        this.retiroPersonalRepository = retiroPersonalRepository;
        this.empleadoRepository = empleadoRepository;
        this.tipoRetiroRepository = tipoRetiroRepository;
        this.estadoEmpleadoRepository = estadoEmpleadoRepository;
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
    public List<RetiroPersonal> listarHistorial() {
        return retiroPersonalRepository.findTodosConDetalle();
    }

    @Override
    @Transactional
    public RetiroPersonal registrar(Long idEmpleado, LocalDate fechaRetiro, String tipoRetiro, String motivo) {
        Empleado empleado = empleadoRepository.findById(idEmpleado)
                .orElseThrow(() -> new IllegalArgumentException("Empleado no encontrado: " + idEmpleado));

        TipoRetiro tipo = tipoRetiroRepository.findByNombreTipoIgnoreCase(tipoRetiro)
                .orElseThrow(() -> new IllegalArgumentException("Tipo de retiro no encontrado: " + tipoRetiro));

        RetiroPersonal retiro = new RetiroPersonal();
        retiro.setEmpleado(empleado);
        retiro.setTipoRetiro(tipo);
        retiro.setFechaRetiro(fechaRetiro != null ? fechaRetiro : LocalDate.now());
        retiro.setMotivo(motivo);
        retiro = retiroPersonalRepository.save(retiro);

        EstadoEmpleado estadoInactivo = estadoEmpleadoRepository.findByNombreIgnoreCase("inactivo")
                .orElseThrow(() -> new IllegalStateException("Falta el catálogo estado_empleado='inactivo'"));
        empleado.setEstadoEmpleado(estadoInactivo);
        empleadoRepository.save(empleado);

        return retiro;
    }
}
