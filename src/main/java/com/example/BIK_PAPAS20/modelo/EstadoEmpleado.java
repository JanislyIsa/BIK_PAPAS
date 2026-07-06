package com.example.BIK_PAPAS20.modelo;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "estado_empleado")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstadoEmpleado {

    @Id
    @SequenceGenerator(name = "seq_estado_empleado_gen", sequenceName = "seq_estado_empleado", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_estado_empleado_gen")
    @Column(name = "id_estado_empleado")
    private Long idEstadoEmpleado;

    @Column(name = "nombre", length = 20, nullable = false)
    private String nombre;
}
