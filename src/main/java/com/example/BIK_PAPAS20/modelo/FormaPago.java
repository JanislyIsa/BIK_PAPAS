package com.example.BIK_PAPAS20.modelo;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "forma_pago")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FormaPago {

    @Id
    @SequenceGenerator(name = "seq_forma_pago_gen", sequenceName = "seq_forma_pago", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_forma_pago_gen")
    @Column(name = "id_forma")
    private Long idForma;

    @Column(name = "nombre", length = 50, nullable = false, unique = true)
    private String nombre;
}
