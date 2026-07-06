package com.example.BIK_PAPAS20.modelo;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "persona")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Persona {

    @Id
    @SequenceGenerator(name = "seq_persona_gen", sequenceName = "seq_persona", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_persona_gen")
    @Column(name = "id_persona")
    private Long idPersona;

    @NotBlank(message = "El nombre es obligatorio")
    @Column(name = "nombre", length = 60, nullable = false)
    private String nombre;

    @NotBlank(message = "El apellido es obligatorio")
    @Column(name = "apellido", length = 60, nullable = false)
    private String apellido;

    @NotBlank(message = "El DNI es obligatorio")
    @Column(name = "dni", length = 15, nullable = false, unique = true)
    private String dni;

    @Pattern(regexp = "[MF]", message = "El sexo debe ser 'M' o 'F'")
    @Column(name = "sexo", length = 1, nullable = false)
    private String sexo;

    @Column(name = "telefono", length = 15)
    private String telefono;

    @Column(name = "direccion", length = 150)
    private String direccion;
}
