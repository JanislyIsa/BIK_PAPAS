package com.example.BIK_PAPAS20.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PagoViewController {

    /**
     * Por ahora el detalle del pedido a pagar se pasa desde /orden al navegador
     * (sessionStorage) y esta vista solo se encarga de mostrar la pantalla de pago.
     * Cuando se conecte el flujo completo de pagos (DetalleOrden + Pago), este
     * método puede recibir el id de la orden y cargarla desde el backend.
     */
    @GetMapping("/pago")
    public String pago() {
        return "pago";
    }
}
