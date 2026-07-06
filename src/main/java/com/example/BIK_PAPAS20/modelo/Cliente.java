package com.example.BIK_PAPAS20.modelo;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "cliente")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Cliente {

    @Id
    @SequenceGenerator(name = "seq_cliente_gen", sequenceName = "seq_cliente", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_cliente_gen")
    @Column(name = "id_cliente")
    private Long idCliente;

    @NotBlank(message = "El nombre del cliente es obligatorio")
    @Column(name = "nombre", length = 100, nullable = false)
    private String nombre;

    @Column(name = "datos_contacto", length = 200)
    private String datosContacto;
}
