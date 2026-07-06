package com.example.BIK_PAPAS20.modelo;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "orden")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Orden {

    @Id
    @SequenceGenerator(name = "seq_orden_gen", sequenceName = "seq_orden", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_orden_gen")
    @Column(name = "id_orden")
    private Long idOrden;

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora = LocalDateTime.now();

    /** pendiente | en_preparacion | listo_para_entregar | entregado */
    @Column(name = "estado", length = 30, nullable = false)
    private String estado = "pendiente";

    @Column(name = "monto_total", precision = 10, scale = 2, nullable = false)
    private BigDecimal montoTotal = BigDecimal.ZERO;

    /** pendiente | completado | fallido */
    @Column(name = "estado_pago", length = 20, nullable = false)
    private String estadoPago = "pendiente";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_cliente", nullable = false)
    private Cliente cliente;
}
