package com.example.BIK_PAPAS20.controller;

import com.example.BIK_PAPAS20.modelo.Orden;
import com.example.BIK_PAPAS20.modelo.Producto;
import com.example.BIK_PAPAS20.modelo.SesionCaja;
import com.example.BIK_PAPAS20.repository.EmpleadoRepository;
import com.example.BIK_PAPAS20.repository.OrdenRepository;
import com.example.BIK_PAPAS20.repository.ProductoRepository;
import com.example.BIK_PAPAS20.repository.SesionCajaRepository;
import com.example.BIK_PAPAS20.repository.VentaRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Controller
public class DashboardController {

    private final VentaRepository ventaRepository;
    private final SesionCajaRepository sesionCajaRepository;
    private final EmpleadoRepository empleadoRepository;
    private final OrdenRepository ordenRepository;
    private final ProductoRepository productoRepository;

    public DashboardController(VentaRepository ventaRepository,
                               SesionCajaRepository sesionCajaRepository,
                               EmpleadoRepository empleadoRepository,
                               OrdenRepository ordenRepository,
                               ProductoRepository productoRepository) {
        this.ventaRepository = ventaRepository;
        this.sesionCajaRepository = sesionCajaRepository;
        this.empleadoRepository = empleadoRepository;
        this.ordenRepository = ordenRepository;
        this.productoRepository = productoRepository;
    }

    @GetMapping("/dashboard")
    @Transactional(readOnly = true)
    public String dashboard(Model model) {

        BigDecimal ventasHoy = ventaRepository.sumTotalByFecha(LocalDate.now());
        BigDecimal ventasAyer = ventaRepository.sumTotalByFecha(LocalDate.now().minusDays(1));
        model.addAttribute("ventasHoy", ventasHoy);

        String variacionVentas = "—";
        if (ventasAyer != null && ventasAyer.compareTo(BigDecimal.ZERO) > 0) {
            double pct = (ventasHoy.subtract(ventasAyer).doubleValue() / ventasAyer.doubleValue()) * 100;
            variacionVentas = String.format("%+.0f%%", pct);
        }
        model.addAttribute("variacionVentas", variacionVentas);
        model.addAttribute("variacionPositiva", ventasHoy.compareTo(ventasAyer != null ? ventasAyer : BigDecimal.ZERO) >= 0);

        BigDecimal saldoCaja = sesionCajaRepository.sumSaldoSesionesAbiertas();
        model.addAttribute("saldoCaja", saldoCaja);

        List<SesionCaja> sesionesAbiertas = sesionCajaRepository.findSesionesAbiertas();
        boolean cajaCoincide = sesionesAbiertas.stream().allMatch(sc -> {
            if (sc.getMontoEfectivoCierre() == null && sc.getMontoYapePlin() == null) return true;
            BigDecimal declarado = (sc.getMontoEfectivoCierre() != null ? sc.getMontoEfectivoCierre() : BigDecimal.ZERO)
                    .add(sc.getMontoYapePlin() != null ? sc.getMontoYapePlin() : BigDecimal.ZERO);
            BigDecimal sistema = sc.getTotalVentasSistema() != null ? sc.getTotalVentasSistema() : BigDecimal.ZERO;
            return declarado.compareTo(sistema) == 0;
        });
        model.addAttribute("cajaCoincide", cajaCoincide);
        model.addAttribute("sesionAbierta", !sesionesAbiertas.isEmpty());

        long stockBajo = productoRepository.countStockBajo(10);
        List<Producto> productosStockBajo = productoRepository.findStockBajo(10);
        model.addAttribute("stockBajoCount", stockBajo);
        model.addAttribute("productosStockBajo", productosStockBajo.stream().limit(5).toList());

        long empleadosActivos = empleadoRepository.countActivos();
        model.addAttribute("empleadosActivos", empleadosActivos);

        List<Orden> ultimasOrdenes = ordenRepository.findUltimasOrdenes(PageRequest.of(0, 4)).getContent();
        model.addAttribute("ultimasOrdenes", ultimasOrdenes);

        LocalDateTime hace7Dias = LocalDateTime.now().minusDays(6).withHour(0).withMinute(0);
        List<Object[]> ventasSemana = ventaRepository.ventasPorDia(hace7Dias);
        // Convertir a JSON-friendly: "[820,940,...]"
        StringBuilder labelsJson = new StringBuilder("[");
        StringBuilder datosJson = new StringBuilder("[");
        for (int i = 0; i < ventasSemana.size(); i++) {
            Object[] row = ventasSemana.get(i);
            labelsJson.append("\"").append(row[0]).append("\"");
            datosJson.append(row[1]);
            if (i < ventasSemana.size() - 1) { labelsJson.append(","); datosJson.append(","); }
        }
        labelsJson.append("]"); datosJson.append("]");
        model.addAttribute("grafLabels", labelsJson.toString());
        model.addAttribute("grafDatos", datosJson.toString());

        List<SesionCaja> todasSesiones = sesionCajaRepository.findAllConUsuario();
        model.addAttribute("sesiones", todasSesiones.stream().limit(3).toList());

        return "dashboard";
    }
}
