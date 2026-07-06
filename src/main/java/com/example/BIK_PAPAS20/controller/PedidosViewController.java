package com.example.BIK_PAPAS20.controller;

import com.example.BIK_PAPAS20.repository.OrdenRepository;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PedidosViewController {

    private final OrdenRepository ordenRepository;

    public PedidosViewController(OrdenRepository ordenRepository) {
        this.ordenRepository = ordenRepository;
    }

    @GetMapping("/pedidos")
    @Transactional(readOnly = true)
    public String pedidos(Model model) {
        model.addAttribute("pedidos", ordenRepository.findAllConCliente());
        return "pedidos";
    }
}
