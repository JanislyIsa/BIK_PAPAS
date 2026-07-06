package com.example.BIK_PAPAS20.modelo;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "estado_cargo")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstadoCargo {

    @Id
    @SequenceGenerator(name = "seq_estado_cargo_gen", sequenceName = "seq_estado_cargo", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_estado_cargo_gen")
    @Column(name = "id_estado_cargo")
    private Long idEstadoCargo;

    @Column(name = "nombre", length = 20, nullable = false)
    private String nombre;
}
