package com.example.BIK_PAPAS20.controller;

import com.example.BIK_PAPAS20.service.PostulanteService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PostulanteViewController {

    private final PostulanteService postulanteService;

    public PostulanteViewController(PostulanteService postulanteService) {
        this.postulanteService = postulanteService;
    }

    @GetMapping("/postulantes")
    @Transactional(readOnly = true)
    public String postulantes(Model model) {
        model.addAttribute("postulantes", postulanteService.listarResumen());
        return "postulantes";
    }

    @PostMapping("/postulantes")
    public String registrar(@RequestParam String nombre,
                             @RequestParam String apellido,
                             @RequestParam String dni,
                             @RequestParam(required = false) String sexo,
                             @RequestParam(required = false) String telefono,
                             @RequestParam(required = false) String direccion,
                             RedirectAttributes redirectAttributes) {
        try {
            postulanteService.registrar(nombre, apellido, dni, sexo, telefono, direccion, null);
            redirectAttributes.addFlashAttribute("mensajeExito", "Postulante registrado correctamente.");
        } catch (DataIntegrityViolationException e) {
            // Causa mas comun: ya existe una persona con ese mismo DNI (uq_persona_dni),
            // o la secuencia seq_persona quedo desincronizada con datos insertados
            // manualmente en el pasado (por ejemplo con un script antiguo que usaba
            // IDs fijos en vez de la secuencia). Ver database/06_resync_sequences.sql.
            redirectAttributes.addFlashAttribute("mensajeError",
                    "No se pudo registrar el postulante: el DNI ingresado ya existe o hubo un conflicto de datos. " +
                    "Verifica el DNI e intenta nuevamente.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensajeError",
                    "No se pudo registrar el postulante debido a un error inesperado. Intenta nuevamente.");
        }
        return "redirect:/postulantes";
    }

    @PostMapping("/postulantes/{id}/aprobar")
    public String aprobar(@PathVariable Long id) {
        postulanteService.evaluar(id, "aprobado");
        return "redirect:/postulantes";
    }

    @PostMapping("/postulantes/{id}/rechazar")
    public String rechazar(@PathVariable Long id) {
        postulanteService.evaluar(id, "no aprobado");
        return "redirect:/postulantes";
    }
}
