package com.example.BIK_PAPAS20.controller;

import com.example.BIK_PAPAS20.service.ProductoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class OrdenViewController {

    private final ProductoService productoService;

    public OrdenViewController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping("/orden")
    @Transactional(readOnly = true)
    public String orden(Model model, HttpSession session) {
        model.addAttribute("productos", productoService.listarDisponibles());

        // Cliente registrado en el paso previo (/registrar-cliente), guardado en sesión
        model.addAttribute("clienteActualId", session.getAttribute("clienteActualId"));
        model.addAttribute("clienteActualNombre", session.getAttribute("clienteActualNombre"));
        model.addAttribute("clienteActualMesa", session.getAttribute("clienteActualMesa"));

        return "orden";
    }
}
