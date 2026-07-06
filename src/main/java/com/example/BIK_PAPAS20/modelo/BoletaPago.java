package com.example.BIK_PAPAS20.modelo;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "boleta_pago")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BoletaPago {

    @Id
    @SequenceGenerator(name = "seq_boleta_pago_gen", sequenceName = "seq_boleta_pago", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_boleta_pago_gen")
    @Column(name = "id_boleta")
    private Long idBoleta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado empleado;

    @Column(name = "fecha_emision", nullable = false)
    private LocalDate fechaEmision;

    @Column(name = "dias_trabajados", nullable = false)
    private Integer diasTrabajados;

    @Column(name = "sueldo_base", precision = 10, scale = 2, nullable = false)
    private BigDecimal sueldoBase;

    @Column(name = "descuentos", precision = 10, scale = 2, nullable = false)
    private BigDecimal descuentos = BigDecimal.ZERO;

    @Column(name = "sueldo_neto", precision = 10, scale = 2, nullable = false)
    private BigDecimal sueldoNeto;
}
