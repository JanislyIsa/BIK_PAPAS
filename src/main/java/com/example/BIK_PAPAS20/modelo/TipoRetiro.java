package com.example.BIK_PAPAS20.modelo;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "tipo_retiro")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TipoRetiro {

    @Id
    @SequenceGenerator(name = "seq_tipo_retiro_gen", sequenceName = "seq_tipo_retiro", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_tipo_retiro_gen")
    @Column(name = "id_tipo_retiro")
    private Long idTipoRetiro;

    @Column(name = "nombre_tipo", length = 20, nullable = false)
    private String nombreTipo;
}
