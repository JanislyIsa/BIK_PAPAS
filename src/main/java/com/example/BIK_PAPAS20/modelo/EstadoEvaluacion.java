package com.example.BIK_PAPAS20.modelo;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "estado_evaluacion")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstadoEvaluacion {

    @Id
    @SequenceGenerator(name = "seq_estado_eval_gen", sequenceName = "seq_estado_eval", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_estado_eval_gen")
    @Column(name = "id_estado_evaluacion")
    private Long idEstadoEvaluacion;

    @Column(name = "nombre", length = 20, nullable = false)
    private String nombre;
}
