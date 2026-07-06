package com.example.BIK_PAPAS20.controller;

import com.example.BIK_PAPAS20.service.AsistenciaService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Controller
public class AsistenciaViewController {

    private final AsistenciaService asistenciaService;

    public AsistenciaViewController(AsistenciaService asistenciaService) {
        this.asistenciaService = asistenciaService;
    }

    @GetMapping("/asistencia")
    @Transactional(readOnly = true)
    public String asistencia(@RequestParam(required = false) String fecha, Model model) {
        LocalDate dia = parseFechaOAhora(fecha);
        model.addAttribute("fecha", dia);
        model.addAttribute("fechaTexto", dia.format(DateTimeFormatter.ISO_DATE));
        model.addAttribute("filas", asistenciaService.listarParaFecha(dia));
        model.addAttribute("resumen", asistenciaService.resumenDia(dia));
        return "asistencia";
    }

    @PostMapping("/asistencia")
    public String guardar(@RequestParam String fecha, HttpServletRequest request) {
        LocalDate dia = parseFechaOAhora(fecha);

        request.getParameterMap().keySet().stream()
                .filter(nombre -> nombre.startsWith("hi_"))
                .forEach(nombreCampo -> {
                    Long idEmpleado = Long.valueOf(nombreCampo.substring(3));
                    String horaIngreso = request.getParameter("hi_" + idEmpleado);
                    String horaSalida = request.getParameter("hs_" + idEmpleado);
                    if ((horaIngreso != null && !horaIngreso.isBlank())
                            || (horaSalida != null && !horaSalida.isBlank())) {
                        asistenciaService.registrar(idEmpleado, dia, horaIngreso, horaSalida);
                    }
                });

        return "redirect:/asistencia?fecha=" + dia.format(DateTimeFormatter.ISO_DATE);
    }

    private LocalDate parseFechaOAhora(String fecha) {
        if (fecha == null || fecha.isBlank()) return LocalDate.now();
        try {
            return LocalDate.parse(fecha);
        } catch (Exception e) {
            return LocalDate.now();
        }
    }
}
