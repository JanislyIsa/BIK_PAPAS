package com.example.BIK_PAPAS20.modelo;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "postulante")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Postulante {

    @Id
    @SequenceGenerator(name = "seq_postulante_gen", sequenceName = "seq_postulante", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_postulante_gen")
    @Column(name = "id_postulante")
    private Long idPostulante;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_persona", nullable = false, unique = true)
    private Persona persona;

    @Column(name = "archivo_cv", length = 255)
    private String archivoCv;


}
