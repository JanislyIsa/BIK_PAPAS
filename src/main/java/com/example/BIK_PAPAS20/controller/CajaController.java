package com.example.BIK_PAPAS20.controller;

import com.example.BIK_PAPAS20.modelo.SesionCaja;
import com.example.BIK_PAPAS20.modelo.Usuario;
import com.example.BIK_PAPAS20.repository.UsuarioRepository;
import com.example.BIK_PAPAS20.service.CajaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/caja")
public class CajaController {

    private final CajaService cajaService;
    private final UsuarioRepository usuarioRepository;

    public CajaController(CajaService cajaService, UsuarioRepository usuarioRepository) {
        this.cajaService = cajaService;
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping("/sesion-actual/{idUsuario}")
    public ResponseEntity<SesionCaja> sesionActual(@PathVariable Long idUsuario) {
        return cajaService.obtenerSesionAbiertaDeUsuario(idUsuario)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @GetMapping("/pendientes")
    public List<SesionCaja> pendientes() {
        return cajaService.listarPendientesDeValidacion();
    }

    @GetMapping("/historial")
    public List<SesionCaja> historial(@RequestParam(defaultValue = "10") int limite) {
        return cajaService.listarHistorialCierres(limite);
    }

    @GetMapping("/{idSesion}/total-sistema")
    public Map<String, BigDecimal> totalSistema(@PathVariable Long idSesion) {
        return Map.of("totalSistema", cajaService.calcularTotalSistema(idSesion));
    }

    @PostMapping("/apertura")
    @ResponseStatus(HttpStatus.CREATED)
    public SesionCaja abrir(@RequestBody Map<String, Object> body) {
        Long idUsuario = Long.valueOf(String.valueOf(body.get("idUsuario")));
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + idUsuario));
        BigDecimal billetes = toBigDecimal(body.get("billetes"));
        BigDecimal monedas = toBigDecimal(body.get("monedas"));
        return cajaService.abrirCaja(usuario, billetes, monedas);
    }

    @PostMapping("/{idSesion}/cierre")
    public SesionCaja declararCierre(@PathVariable Long idSesion, @RequestBody Map<String, Object> body) {
        return cajaService.declararCierre(
                idSesion,
                toBigDecimal(body.get("billetes")),
                toBigDecimal(body.get("monedas")),
                toBigDecimal(body.get("totalYape")),
                toBigDecimal(body.get("totalPlin")),
                body.get("observacion") != null ? String.valueOf(body.get("observacion")) : null
        );
    }

    @PostMapping("/{idSesion}/validacion")
    public SesionCaja validar(@PathVariable Long idSesion, @RequestBody Map<String, Object> body) {
        return cajaService.validarCierre(
                idSesion,
                toBigDecimal(body.get("montoFondoVuelto")),
                body.get("motivo") != null ? String.valueOf(body.get("motivo")) : null
        );
    }

    private BigDecimal toBigDecimal(Object value) {
        if (value == null) return null;
        return new BigDecimal(String.valueOf(value));
    }
}