package com.example.BIK_PAPAS20.modelo;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "producto")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Producto {

    @Id
    @SequenceGenerator(name = "seq_producto_gen", sequenceName = "seq_producto", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_producto_gen")
    @Column(name = "id_producto")
    private Long idProducto;

    @NotBlank(message = "El nombre del producto es obligatorio")
    @Column(name = "nombre_producto", length = 150, nullable = false)
    private String nombreProducto;

    @Min(value = 0, message = "El precio no puede ser negativo")
    @Column(name = "precio", precision = 10, scale = 2, nullable = false)
    private BigDecimal precio;

    @Column(name = "stock_disponible", nullable = false)
    private Integer stockDisponible = 0;

    @Column(name = "disponible", nullable = false, columnDefinition = "NUMBER(1)")
    private Boolean disponible = true;

    /**
     * La tabla PRODUCTO no tiene columna de descripción.
     * Se mantiene este campo como transitorio (no se guarda en BD)
     * únicamente para que dashboard.html (prod.descripcion) no truene
     * mientras se rediseña el HTML.
     */
    @Transient
    public String getDescripcion() {
        return "";
    }
}
