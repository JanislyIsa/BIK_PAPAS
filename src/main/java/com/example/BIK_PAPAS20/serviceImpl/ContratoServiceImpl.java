package com.example.BIK_PAPAS20.serviceImpl;

import com.example.BIK_PAPAS20.modelo.Cargo;
import com.example.BIK_PAPAS20.modelo.Contrato;
import com.example.BIK_PAPAS20.modelo.Empleado;
import com.example.BIK_PAPAS20.modelo.EstadoCargo;
import com.example.BIK_PAPAS20.modelo.EstadoContrato;
import com.example.BIK_PAPAS20.modelo.EstadoEmpleado;
import com.example.BIK_PAPAS20.modelo.Postulante;
import com.example.BIK_PAPAS20.repository.CargoRepository;
import com.example.BIK_PAPAS20.repository.ContratoRepository;
import com.example.BIK_PAPAS20.repository.EmpleadoRepository;
import com.example.BIK_PAPAS20.repository.EstadoCargoRepository;
import com.example.BIK_PAPAS20.repository.EstadoContratoRepository;
import com.example.BIK_PAPAS20.repository.EstadoEmpleadoRepository;
import com.example.BIK_PAPAS20.repository.PostulanteRepository;
import com.example.BIK_PAPAS20.service.ContratoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class ContratoServiceImpl implements ContratoService {

    private final ContratoRepository contratoRepository;
    private final PostulanteRepository postulanteRepository;
    private final EmpleadoRepository empleadoRepository;
    private final CargoRepository cargoRepository;
    private final EstadoCargoRepository estadoCargoRepository;
    private final EstadoContratoRepository estadoContratoRepository;
    private final EstadoEmpleadoRepository estadoEmpleadoRepository;

    public ContratoServiceImpl(ContratoRepository contratoRepository,
                                PostulanteRepository postulanteRepository,
                                EmpleadoRepository empleadoRepository,
                                CargoRepository cargoRepository,
                                EstadoCargoRepository estadoCargoRepository,
                                EstadoContratoRepository estadoContratoRepository,
                                EstadoEmpleadoRepository estadoEmpleadoRepository) {
        this.contratoRepository = contratoRepository;
        this.postulanteRepository = postulanteRepository;
        this.empleadoRepository = empleadoRepository;
        this.cargoRepository = cargoRepository;
        this.estadoCargoRepository = estadoCargoRepository;
        this.estadoContratoRepository = estadoContratoRepository;
        this.estadoEmpleadoRepository = estadoEmpleadoRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Postulante> listarPostulantesDisponibles() {
        return postulanteRepository.findSinContratar();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Contrato> listarTodos() {
        return contratoRepository.findTodosConDetalle();
    }

    @Override
    @Transactional
    public Contrato contratar(Long idPostulante, String nombreCargo, BigDecimal sueldo,
                               LocalDate fechaInicio, LocalDate fechaFin) {
        Postulante postulante = postulanteRepository.findById(idPostulante)
                .orElseThrow(() -> new IllegalArgumentException("Postulante no encontrado: " + idPostulante));

        EstadoEmpleado estadoActivo = estadoEmpleadoRepository.findByNombreIgnoreCase("activo")
                .orElseThrow(() -> new IllegalStateException("Falta el catálogo estado_empleado='activo'"));

        Empleado empleado = new Empleado();
        empleado.setPostulante(postulante);
        empleado.setEstadoEmpleado(estadoActivo);
        empleado.setFechaIngreso(fechaInicio != null ? fechaInicio : LocalDate.now());
        empleado = empleadoRepository.save(empleado);

        Cargo cargo = cargoRepository.findByNombreCargoIgnoreCase(nombreCargo)
                .orElseGet(() -> {
                    EstadoCargo estadoCargoActivo = estadoCargoRepository.findByNombreIgnoreCase("activo")
                            .orElseThrow(() -> new IllegalStateException("Falta el catálogo estado_cargo='activo'"));
                    Cargo nuevo = new Cargo();
                    nuevo.setNombreCargo(nombreCargo);
                    nuevo.setEstadoCargo(estadoCargoActivo);
                    return cargoRepository.save(nuevo);
                });

        EstadoContrato estadoVigente = estadoContratoRepository.findByNombreIgnoreCase("vigente")
                .orElseThrow(() -> new IllegalStateException("Falta el catálogo estado_contrato='vigente'"));

        Contrato contrato = new Contrato();
        contrato.setEmpleado(empleado);
        contrato.setCargo(cargo);
        contrato.setEstadoContrato(estadoVigente);
        contrato.setFechaInicio(fechaInicio != null ? fechaInicio : LocalDate.now());
        contrato.setFechaFin(fechaFin);
        contrato.setSueldo(sueldo);
        return contratoRepository.save(contrato);
    }
}
