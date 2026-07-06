package com.example.BIK_PAPAS20.modelo;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "cargo")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Cargo {

    @Id
    @SequenceGenerator(name = "seq_cargo_gen", sequenceName = "seq_cargo", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_cargo_gen")
    @Column(name = "id_cargo")
    private Long idCargo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_estado_cargo", nullable = false)
    private EstadoCargo estadoCargo;

    @NotBlank(message = "El nombre del cargo es obligatorio")
    @Column(name = "nombre_cargo", length = 80, nullable = false)
    private String nombreCargo;

    @Column(name = "descripcion", length = 255)
    private String descripcion;
}
