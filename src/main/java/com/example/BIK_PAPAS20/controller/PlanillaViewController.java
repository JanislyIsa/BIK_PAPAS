package com.example.BIK_PAPAS20.controller;

import com.example.BIK_PAPAS20.modelo.Contrato;
import com.example.BIK_PAPAS20.service.BoletaPagoService;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

@Controller
public class PlanillaViewController {

    private final BoletaPagoService boletaPagoService;

    public PlanillaViewController(BoletaPagoService boletaPagoService) {
        this.boletaPagoService = boletaPagoService;
    }

    @GetMapping("/planilla")
    @Transactional(readOnly = true)
    public String planilla(@RequestParam(required = false) Long idEmpleado, Model model) {
        model.addAttribute("empleados", boletaPagoService.listarEmpleadosActivos());
        model.addAttribute("boletas", boletaPagoService.listarHistorial());
        model.addAttribute("idEmpleadoSeleccionado", idEmpleado);

        if (idEmpleado != null) {
            Optional<Contrato> contrato = boletaPagoService.contratoVigente(idEmpleado);
            model.addAttribute("contratoVigente", contrato.orElse(null));
            model.addAttribute("diasTrabajados", boletaPagoService.diasTrabajadosMesActual(idEmpleado));
        }
        return "planilla";
    }

    @PostMapping("/planilla/generar")
    public String generar(@RequestParam Long idEmpleado, @RequestParam Integer diasTrabajados) {
        boletaPagoService.generar(idEmpleado, diasTrabajados);
        return "redirect:/planilla?idEmpleado=" + idEmpleado;
    }
}
