package com.example.BIK_PAPAS20.modelo;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "sesion_caja")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SesionCaja {

    @Id
    @SequenceGenerator(name = "seq_sesion_caja_gen", sequenceName = "seq_sesion_caja", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_sesion_caja_gen")
    @Column(name = "id_sesion")
    private Long idSesion;

    @Column(name = "fecha_apertura", nullable = false)
    private LocalDate fechaApertura = LocalDate.now();

    @Column(name = "monto_apertura", precision = 10, scale = 2, nullable = false)
    private BigDecimal montoApertura;

    @Column(name = "fecha_cierre")
    private LocalDate fechaCierre;

    @Column(name = "monto_efectivo_cierre", precision = 10, scale = 2)
    private BigDecimal montoEfectivoCierre;

    @Column(name = "monto_yape_plin", precision = 10, scale = 2)
    private BigDecimal montoYapePlin;

    @Column(name = "total_ventas_sistema", precision = 10, scale = 2)
    private BigDecimal totalVentasSistema;

    @Column(name = "observacion", length = 500)
    private String observacion;

    @Column(name = "motivo", length = 255)
    private String motivo;

    @Column(name = "monto_fondo_vuelto", precision = 10, scale = 2)
    private BigDecimal montoFondoVuelto;

    /** ABIERTA | CERRADA */
    @Column(name = "estado_sesion", length = 10, nullable = false)
    private String estadoSesion = "ABIERTA";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;
}
