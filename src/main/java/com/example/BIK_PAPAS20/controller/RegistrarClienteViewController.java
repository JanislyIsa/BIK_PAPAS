package com.example.BIK_PAPAS20.controller;

import com.example.BIK_PAPAS20.modelo.Cliente;
import com.example.BIK_PAPAS20.service.ClienteService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class RegistrarClienteViewController {

    private final ClienteService clienteService;

    public RegistrarClienteViewController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping("/registrar-cliente")
    public String mostrarFormulario() {
        return "registrar-cliente";
    }

    /**
     * Registra (persiste) al cliente y lo deja guardado en la sesión HTTP
     * para que el paso siguiente (/orden) sepa para quién es el pedido.
     */
    @PostMapping("/registrar-cliente")
    public String registrar(@RequestParam String nombre,
                             @RequestParam(required = false) String datosContacto,
                             @RequestParam(required = false) String mesa,
                             HttpSession session) {

        Cliente cliente = new Cliente();
        cliente.setNombre(nombre);
        cliente.setDatosContacto(datosContacto);
        cliente = clienteService.guardar(cliente);

        session.setAttribute("clienteActualId", cliente.getIdCliente());
        session.setAttribute("clienteActualNombre", cliente.getNombre());
        session.setAttribute("clienteActualMesa", (mesa == null || mesa.isBlank()) ? "Mesa 01" : mesa);

        return "redirect:/orden";
    }
}
