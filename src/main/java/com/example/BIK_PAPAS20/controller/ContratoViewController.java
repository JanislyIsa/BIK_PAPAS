package com.example.BIK_PAPAS20.controller;

import com.example.BIK_PAPAS20.service.ContratoService;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.time.LocalDate;

@Controller
public class ContratoViewController {

    private final ContratoService contratoService;

    public ContratoViewController(ContratoService contratoService) {
        this.contratoService = contratoService;
    }

    @GetMapping("/contrato")
    @Transactional(readOnly = true)
    public String contrato(Model model) {
        model.addAttribute("postulantesDisponibles", contratoService.listarPostulantesDisponibles());
        model.addAttribute("contratos", contratoService.listarTodos());
        return "contrato";
    }

    @PostMapping("/contrato")
    public String contratar(@RequestParam Long idPostulante,
                             @RequestParam String cargo,
                             @RequestParam BigDecimal sueldo,
                             @RequestParam(required = false) String fechaInicio,
                             @RequestParam(required = false) String fechaFin) {
        LocalDate inicio = (fechaInicio != null && !fechaInicio.isBlank()) ? LocalDate.parse(fechaInicio) : LocalDate.now();
        LocalDate fin = (fechaFin != null && !fechaFin.isBlank()) ? LocalDate.parse(fechaFin) : null;
        contratoService.contratar(idPostulante, cargo, sueldo, inicio, fin);
        return "redirect:/contrato";
    }
}
