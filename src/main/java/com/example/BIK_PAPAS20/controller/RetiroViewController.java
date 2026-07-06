package com.example.BIK_PAPAS20.controller;

import com.example.BIK_PAPAS20.service.RetiroPersonalService;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@Controller
public class RetiroViewController {

    private final RetiroPersonalService retiroPersonalService;

    public RetiroViewController(RetiroPersonalService retiroPersonalService) {
        this.retiroPersonalService = retiroPersonalService;
    }

    @GetMapping("/retiro")
    @Transactional(readOnly = true)
    public String retiro(Model model) {
        model.addAttribute("empleados", retiroPersonalService.listarEmpleadosActivos());
        model.addAttribute("historial", retiroPersonalService.listarHistorial());
        return "retiro";
    }

    @PostMapping("/retiro")
    public String registrar(@RequestParam Long idEmpleado,
                             @RequestParam(required = false) String fechaRetiro,
                             @RequestParam String tipoRetiro,
                             @RequestParam(required = false) String motivo) {
        LocalDate fecha = (fechaRetiro != null && !fechaRetiro.isBlank()) ? LocalDate.parse(fechaRetiro) : LocalDate.now();
        retiroPersonalService.registrar(idEmpleado, fecha, tipoRetiro, motivo);
        return "redirect:/retiro";
    }
}
