package com.example.BIK_PAPAS20.controller;

import com.example.BIK_PAPAS20.modelo.SesionCaja;
import com.example.BIK_PAPAS20.modelo.Usuario;
import com.example.BIK_PAPAS20.service.CajaService;
import com.example.BIK_PAPAS20.service.UsuarioService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/caja")
public class CajaViewController {

    private final CajaService cajaService;
    private final UsuarioService usuarioService;

    public CajaViewController(CajaService cajaService, UsuarioService usuarioService) {
        this.cajaService = cajaService;
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public String index() {
        return "redirect:/caja/apertura";
    }

    @GetMapping("/apertura")
    @Transactional(readOnly = true)
    public String apertura(Model model, Authentication authentication) {
        Usuario usuario = usuarioActual(authentication);
        Optional<SesionCaja> sesionAbierta = cajaService.obtenerSesionAbiertaDeUsuario(usuario.getIdUsuario());

        model.addAttribute("sesionAbierta", sesionAbierta.orElse(null));
        model.addAttribute("tieneCajaAbierta", sesionAbierta.isPresent());
        return "caja-apertura";
    }

    @PostMapping("/apertura")
    public String abrirCaja(@RequestParam(required = false) BigDecimal billetes,
                            @RequestParam(required = false) BigDecimal monedas,
                            Authentication authentication,
                            RedirectAttributes redirectAttributes) {
        Usuario usuario = usuarioActual(authentication);
        try {
            cajaService.abrirCaja(usuario, billetes, monedas);
            redirectAttributes.addFlashAttribute("mensajeExito", "Caja abierta correctamente para el turno actual.");
        } catch (IllegalStateException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("mensajeError", e.getMessage());
        }
        return "redirect:/caja/apertura";
    }


    @GetMapping("/cierre")
    @Transactional(readOnly = true)
    public String cierre(Model model, Authentication authentication) {
        Usuario usuario = usuarioActual(authentication);
        Optional<SesionCaja> sesionOpt = cajaService.obtenerSesionAbiertaDeUsuario(usuario.getIdUsuario());

        model.addAttribute("sesion", sesionOpt.orElse(null));
        model.addAttribute("tieneCajaAbierta", sesionOpt.isPresent());

        BigDecimal totalSistema = sesionOpt
                .map(sc -> cajaService.calcularTotalSistema(sc.getIdSesion()))
                .orElse(BigDecimal.ZERO);
        model.addAttribute("totalSistema", totalSistema);

        model.addAttribute("historial", cajaService.listarHistorialCierres(5));
        return "caja-cierre";
    }

    @PostMapping("/cierre")
    public String declararCierre(@RequestParam(required = false) BigDecimal billetes,
                                 @RequestParam(required = false) BigDecimal monedas,
                                 @RequestParam(required = false) BigDecimal totalYape,
                                 @RequestParam(required = false) BigDecimal totalPlin,
                                 @RequestParam(required = false) String observaciones,
                                 Authentication authentication,
                                 RedirectAttributes redirectAttributes) {
        Usuario usuario = usuarioActual(authentication);
        try {
            SesionCaja sesion = cajaService.obtenerSesionAbiertaDeUsuario(usuario.getIdUsuario())
                    .orElseThrow(() -> new IllegalStateException("No tiene una caja abierta para declarar el cierre."));
            cajaService.declararCierre(sesion.getIdSesion(), billetes, monedas, totalYape, totalPlin, observaciones);
            redirectAttributes.addFlashAttribute("mensajeExito",
                    "Cierre declarado correctamente. Queda pendiente de validación por un administrador.");
        } catch (IllegalStateException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("mensajeError", e.getMessage());
        }
        return "redirect:/caja/cierre";
    }

    @GetMapping("/validacion")
    @Transactional(readOnly = true)
    public String validacion(@RequestParam(required = false) Long idSesion, Model model) {
        List<SesionCaja> pendientes = cajaService.listarPendientesDeValidacion();
        SesionCaja seleccionada = cajaService.obtenerPendienteDeValidacion(idSesion).orElse(null);

        model.addAttribute("pendientes", pendientes);
        model.addAttribute("sesion", seleccionada);

        if (seleccionada != null) {
            BigDecimal efectivo = seleccionada.getMontoEfectivoCierre() != null ? seleccionada.getMontoEfectivoCierre() : BigDecimal.ZERO;
            BigDecimal digital = seleccionada.getMontoYapePlin() != null ? seleccionada.getMontoYapePlin() : BigDecimal.ZERO;
            BigDecimal sistema = seleccionada.getTotalVentasSistema() != null ? seleccionada.getTotalVentasSistema() : BigDecimal.ZERO;

            BigDecimal totalDeclarado = efectivo.add(digital);
            model.addAttribute("totalDeclarado", totalDeclarado);
            model.addAttribute("diferencia", totalDeclarado.subtract(sistema));
        }
        return "caja-validacion";
    }

    @PostMapping("/validacion")
    public String confirmarValidacion(@RequestParam Long idSesion,
                                      @RequestParam(required = false) BigDecimal montoFondoVuelto,
                                      @RequestParam(required = false) String observacion,
                                      RedirectAttributes redirectAttributes) {
        try {
            cajaService.validarCierre(idSesion, montoFondoVuelto, observacion);
            redirectAttributes.addFlashAttribute("mensajeExito",
                    "Validación confirmada. El ciclo de caja se cerró y el retiro de ganancias quedó registrado.");
        } catch (IllegalStateException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("mensajeError", e.getMessage());
        }
        return "redirect:/caja/validacion";
    }

    private Usuario usuarioActual(Authentication authentication) {
        Usuario usuario = usuarioService.buscarPorUsername(authentication.getName());
        if (usuario == null) {
            throw new IllegalStateException("No se pudo identificar al usuario autenticado.");
        }
        return usuario;
    }
}