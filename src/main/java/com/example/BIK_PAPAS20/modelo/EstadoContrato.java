package com.example.BIK_PAPAS20.modelo;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "estado_contrato")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstadoContrato {

    @Id
    @SequenceGenerator(name = "seq_estado_contrato_gen", sequenceName = "seq_estado_contrato", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_estado_contrato_gen")
    @Column(name = "id_estado_contrato")
    private Long idEstadoContrato;

    @Column(name = "nombre", length = 20, nullable = false)
    private String nombre;
}
