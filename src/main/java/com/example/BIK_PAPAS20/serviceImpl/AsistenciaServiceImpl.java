package com.example.BIK_PAPAS20.serviceImpl;

import com.example.BIK_PAPAS20.dto.AsistenciaFila;
import com.example.BIK_PAPAS20.modelo.Asistencia;
import com.example.BIK_PAPAS20.modelo.Empleado;
import com.example.BIK_PAPAS20.modelo.Persona;
import com.example.BIK_PAPAS20.repository.AsistenciaRepository;
import com.example.BIK_PAPAS20.repository.EmpleadoRepository;
import com.example.BIK_PAPAS20.service.AsistenciaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class AsistenciaServiceImpl implements AsistenciaService {

    private static final DateTimeFormatter HHMM = DateTimeFormatter.ofPattern("HH:mm");
    private static final LocalTime HORA_TOLERANCIA = LocalTime.of(8, 0);

    private final AsistenciaRepository asistenciaRepository;
    private final EmpleadoRepository empleadoRepository;

    public AsistenciaServiceImpl(AsistenciaRepository asistenciaRepository,
                                  EmpleadoRepository empleadoRepository) {
        this.asistenciaRepository = asistenciaRepository;
        this.empleadoRepository = empleadoRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AsistenciaFila> listarParaFecha(LocalDate fecha) {
        List<Empleado> activos = empleadoRepository.findActivosOrdenados();
        LocalDate inicioMes = fecha.withDayOfMonth(1);
        LocalDate finMes = fecha.withDayOfMonth(fecha.lengthOfMonth());

        return activos.stream().map(emp -> {
            Persona per = emp.getPostulante().getPersona();
            String nombreCompleto = per.getNombre() + " " + per.getApellido();
            String iniciales = "" +
                    (per.getNombre().isEmpty() ? '?' : Character.toUpperCase(per.getNombre().charAt(0))) +
                    (per.getApellido().isEmpty() ? '?' : Character.toUpperCase(per.getApellido().charAt(0)));

            Optional<Asistencia> registro = asistenciaRepository
                    .findByEmpleado_IdEmpleadoAndFecha(emp.getIdEmpleado(), fecha);

            String ingreso = registro.map(Asistencia::getHoraIngreso).map(HHMM::format).orElse(null);
            String salida = registro.map(Asistencia::getHoraSalida).map(HHMM::format).orElse(null);

            long diasMes = asistenciaRepository.countByEmpleado_IdEmpleadoAndFechaBetween(
                    emp.getIdEmpleado(), inicioMes, finMes);

            return new AsistenciaFila(emp.getIdEmpleado(), nombreCompleto, iniciales, ingreso, salida, diasMes);
        }).toList();
    }

    @Override
    @Transactional
    public void registrar(Long idEmpleado, LocalDate fecha, String horaIngreso, String horaSalida) {
        Empleado empleado = empleadoRepository.findById(idEmpleado)
                .orElseThrow(() -> new IllegalArgumentException("Empleado no encontrado: " + idEmpleado));

        Asistencia asistencia = asistenciaRepository
                .findByEmpleado_IdEmpleadoAndFecha(idEmpleado, fecha)
                .orElseGet(() -> {
                    Asistencia nueva = new Asistencia();
                    nueva.setEmpleado(empleado);
                    nueva.setFecha(fecha);
                    return nueva;
                });

        asistencia.setHoraIngreso(parseHora(fecha, horaIngreso));
        asistencia.setHoraSalida(parseHora(fecha, horaSalida));
        asistenciaRepository.save(asistencia);
    }

    private LocalDateTime parseHora(LocalDate fecha, String horaTexto) {
        if (horaTexto == null || horaTexto.isBlank()) return null;
        try {
            LocalTime hora = LocalTime.parse(horaTexto.trim(), HHMM);
            return LocalDateTime.of(fecha, hora);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> resumenDia(LocalDate fecha) {
        List<Empleado> activos = empleadoRepository.findActivosOrdenados();
        List<Asistencia> registrosDia = asistenciaRepository.findByFecha(fecha);

        long presentes = registrosDia.stream().filter(a -> a.getHoraIngreso() != null).count();
        long tardanzas = registrosDia.stream()
                .filter(a -> a.getHoraIngreso() != null && a.getHoraIngreso().toLocalTime().isAfter(HORA_TOLERANCIA))
                .count();
        long totalPlanilla = activos.size();
        long faltas = Math.max(0, totalPlanilla - presentes);

        Map<String, Long> resumen = new LinkedHashMap<>();
        resumen.put("presentes", presentes);
        resumen.put("faltas", faltas);
        resumen.put("tardanzas", tardanzas);
        resumen.put("totalPlanilla", totalPlanilla);
        return resumen;
    }
}
