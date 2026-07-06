package com.example.BIK_PAPAS20.modelo;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "retiro_personal")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RetiroPersonal {

    @Id
    @SequenceGenerator(name = "seq_retiro_gen", sequenceName = "seq_retiro", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_retiro_gen")
    @Column(name = "id_retiro")
    private Long idRetiro;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_empleado", nullable = false, unique = true)
    private Empleado empleado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_tipo_retiro", nullable = false)
    private TipoRetiro tipoRetiro;

    @Column(name = "fecha_retiro", nullable = false)
    private LocalDate fechaRetiro;

    @Column(name = "motivo", length = 255)
    private String motivo;
}
