package com.example.BIK_PAPAS20.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class TicketViewController {

    /**
     * El ticket se pinta hoy con los datos que dejó /pago en sessionStorage.
     * Cuando exista un TicketService/TicketRepository conectado, este método
     * puede recibir /ticket/{idOrden} y cargar el ticket real desde la BD.
     */
    @GetMapping("/ticket")
    public String ticket() {
        return "ticket";
    }
}
